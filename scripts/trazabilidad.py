#!/usr/bin/env python3
"""
Trazabilidad requisito -> criterio de aceptacion (CA) -> prueba automatizada.

Genera la matriz maestra (RD-012) y la lista de pendientes por responsable a partir de:
  1. docs/requirements/SRS.md        (seccion 11.3 y tablas de criterios de aceptacion)
  2. las pruebas del repositorio     (backend/src/test y frontend/src; etiquetas CA-xxx-n)
  3. docs/testing/mapeo-ca.csv       (mapeo editable a mano: estados, componentes, notas)
  4. backend/target/surefire-reports (opcional; resultado real de cada prueba)

Uso (desde la raiz del repositorio):
  python3 scripts/trazabilidad.py matriz                   # genera la matriz y los pendientes
  python3 scripts/trazabilidad.py etiquetar                # muestra que etiquetas se corregirian
  python3 scripts/trazabilidad.py etiquetar --aplicar      # las escribe en las pruebas Java
  python3 scripts/trazabilidad.py plantilla                # agrega al CSV los CA que falten

Solo usa la biblioteca estandar de Python 3.8+.
"""
import argparse
import collections
import csv
import datetime
import difflib
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
SRS = RAIZ / "docs" / "requirements" / "SRS.md"
MAPEO = RAIZ / "docs" / "testing" / "mapeo-ca.csv"
SALIDA = RAIZ / "docs" / "testing"
TESTS_BACK = RAIZ / "backend" / "src" / "test"
TESTS_FRONT = RAIZ / "frontend" / "src"
SUREFIRE = RAIZ / "backend" / "target" / "surefire-reports"

# Editable: quien responde por cada modulo (Sec. 10.1 del SRS: "autor de cada modulo").
RESPONSABLES = {
    "Gestión Maestra": "Vero / Marce (clientes)",
    "Compras": "Vero",
    "Inventario": "Vero",
    "Ventas": "Marce",
    "Contabilidad": "Marce",
    "Nómina y RR. HH.": "Marce",
    "Reportería": "Marce",
    "Seguridad": "Victor",
}

# Carpeta de pruebas Java -> modulo (solo para detectar etiquetas puestas en el modulo equivocado)
MODULO_POR_CARPETA = {
    "maestra": "Gestión Maestra",
    "compras": "Compras",
    "inventario": "Inventario",
    "ventas": "Ventas",
    "contabilidad": "Contabilidad",
    "reporteria": "Reportería",
}

ESTADOS_CSV = {"", "AUTO", "PARCIAL", "MANUAL", "PENDIENTE", "NO_IMPLEMENTADO", "RECORTADO"}
CUBIERTOS = {"APROBADO", "ETIQUETADA", "MANUAL"}
ORDEN_PRI = {"Must": 0, "Should": 1, "Could": 2}

RE_CA = re.compile(r"CA-(\d{3}(?:\.\d)?)-(\d+)((?:\s*/\s*\d+)*)")
RE_CA_INCOMPLETA = re.compile(r"CA-(\d{3}(?:\.\d)?)(?![\d.]|-\d)")
RE_TOKEN = re.compile(r"\b(?:RF|CA|RN|AR)-[0-9A-Za-z]+(?:\.\d+)?(?:-\d+)?")
RE_PREFIJO = re.compile(
    r"^\s*((?:(?:RF|CA|RN|AR)-[0-9A-Za-z.\-]+)"
    r"(?:\s*(?:/|,|\by\b)\s*(?:(?:RF|CA|RN|AR)-[0-9A-Za-z.\-]+|\d+))*)\s*:\s*(.*)$",
    re.S,
)
RE_DISPLAY = re.compile(r'@DisplayName\(\s*"((?:[^"\\]|\\.)*)"\s*\)')
RE_METODO = re.compile(r"\bvoid\s+(\w+)\s*\(")
RE_ANOT_TEST = re.compile(r"@(?:Test|ParameterizedTest|RepeatedTest)\b")


# --------------------------------------------------------------------------- utilidades
def extraer_ca(texto):
    """CA-031-1, CA-031-1/2, 'CA-031-1 y CA-031-2' -> lista de ids completos."""
    salida = []
    for m in RE_CA.finditer(texto or ""):
        base = f"CA-{m.group(1)}-"
        salida.append(base + m.group(2))
        for n in re.findall(r"\d+", m.group(3) or ""):
            salida.append(base + n)
    return salida


def humanizar(metodo):
    texto = re.sub(r"(?<!^)(?=[A-Z])", " ", metodo).lower()
    return texto[:1].upper() + texto[1:]


def esc_md(texto):
    return (texto or "").replace("|", "\\|").replace("\n", " ").strip()


def recortar(texto, n=170):
    texto = (texto or "").strip()
    return texto if len(texto) <= n else texto[: n - 1].rstrip() + "…"


def clave_ca(ca):
    m = re.match(r"CA-(\d+)(?:\.(\d+))?-(\d+)", ca)
    return (int(m.group(1)), int(m.group(2) or 0), int(m.group(3))) if m else (999, 0, 0)


# --------------------------------------------------------------------------- SRS
def leer_srs():
    if not SRS.exists():
        sys.exit(f"No se encontro {SRS}. Ejecuta el script desde la raiz del repositorio.")
    md = SRS.read_text(encoding="utf-8")
    ini = md.index("### 11.3 Matriz de requisitos")
    fin = md.index("### 11.4")
    modulo = None
    requisitos = []
    for linea in md[ini:fin].splitlines():
        m = re.match(r"#### 11\.3\.\d+ (.+)", linea)
        if m:
            modulo = m.group(1).strip()
            continue
        if linea.startswith("| RF-"):
            c = [x.strip() for x in linea.strip().strip("|").split("|")]
            rf, pri, _obj, _proc, sprint, cu, cas = c[:7]
            ids = []
            for parte in re.split(r",\s*", cas):
                r = re.match(r"(CA-[\d.]+)-(\d+) a -(\d+)", parte)
                if r:
                    ids += [f"{r.group(1)}-{i}" for i in range(int(r.group(2)), int(r.group(3)) + 1)]
                elif parte.strip():
                    ids.append(parte.strip())
            requisitos.append(dict(rf=rf, pri=pri, sprint=sprint, cu=cu, modulo=modulo, cas=ids))
    escenarios = {}
    for linea in md.splitlines():
        m = re.match(r"^\|\s*(CA-[\d.]+-\d+)\s*\|(.+)\|\s*$", linea)
        if m:
            partes = [p.strip() for p in m.group(2).split("|")]
            if len(partes) >= 3:
                escenarios[m.group(1)] = f"Dado {partes[0][:1].lower() + partes[0][1:]}; cuando {partes[1][:1].lower() + partes[1][1:]}; entonces {partes[2][:1].lower() + partes[2][1:]}"
    return requisitos, escenarios


# --------------------------------------------------------------------------- pruebas
def modulo_de_ruta(ruta):
    partes = ruta.parts
    for carpeta, modulo in MODULO_POR_CARPETA.items():
        if carpeta in partes:
            return modulo
    return None


def leer_pruebas_java():
    pruebas = []
    if not TESTS_BACK.exists():
        return pruebas
    for archivo in sorted(TESTS_BACK.rglob("*.java")):
        lineas = archivo.read_text(encoding="utf-8").splitlines()
        buffer = []
        for linea in lineas:
            s = linea.strip()
            m = RE_METODO.search(s)
            if m and not s.startswith(("//", "*")):
                anot = " ".join(buffer)
                if RE_ANOT_TEST.search(anot):
                    d = RE_DISPLAY.search(anot)
                    display = d.group(1) if d else ""
                    tags = set(extraer_ca(display))
                    for t in re.findall(r'@Tag\(\s*"([^"]*)"', anot):
                        tags.update(extraer_ca(t))
                    pruebas.append(dict(
                        clase=archivo.stem, metodo=m.group(1), display=display,
                        archivo=archivo, tipo="java", tags=tags,
                        incompletas=set(f"CA-{x}" for x in RE_CA_INCOMPLETA.findall(display)),
                    ))
                buffer = []
            elif s.startswith("@") or (buffer and s and not s.endswith(("{", ";", "}"))):
                buffer.append(s)
            elif s:
                buffer = []
    return pruebas


def leer_pruebas_front():
    pruebas = []
    if not TESTS_FRONT.exists():
        return pruebas
    patron = re.compile(r"""\b(?:it|test)\(\s*(['"`])((?:\\.|(?!\1).)*)\1""")
    for archivo in sorted(TESTS_FRONT.rglob("*.spec.ts")):
        texto = archivo.read_text(encoding="utf-8")
        for m in patron.finditer(texto):
            titulo = m.group(2)
            pruebas.append(dict(
                clase=archivo.name, metodo=titulo, display=titulo, archivo=archivo, tipo="ts",
                tags=set(extraer_ca(titulo)),
                incompletas=set(f"CA-{x}" for x in RE_CA_INCOMPLETA.findall(titulo)),
            ))
    return pruebas


def leer_resultados(directorio):
    """(ClaseSimple, nombre) -> PASA | FALLA | OMITIDA. None si no hay reportes."""
    if not directorio or not Path(directorio).exists():
        return None
    resultados = {}
    for xml in Path(directorio).glob("TEST-*.xml"):
        try:
            raiz = ET.parse(xml).getroot()
        except ET.ParseError:
            continue
        for caso in raiz.iter("testcase"):
            clase = (caso.get("classname") or "").split(".")[-1].split("$")[0]
            nombre = (caso.get("name") or "").replace("()", "").strip()
            if caso.find("failure") is not None or caso.find("error") is not None:
                estado = "FALLA"
            elif caso.find("skipped") is not None:
                estado = "OMITIDA"
            else:
                estado = "PASA"
            resultados[(clase, nombre)] = estado
    return resultados or None


def resultado_de(prueba, resultados):
    if resultados is None or prueba["tipo"] != "java":
        return None
    for nombre in (prueba["metodo"], prueba["display"]):
        r = resultados.get((prueba["clase"], nombre))
        if r:
            return r
    return None


# --------------------------------------------------------------------------- CSV
CAMPOS_CSV = ["ca", "estado", "prueba", "componente", "evidencia", "notas"]


def leer_mapeo():
    filas = []
    if MAPEO.exists():
        with MAPEO.open(encoding="utf-8", newline="") as f:
            for fila in csv.DictReader(f):
                fila = {k: (fila.get(k) or "").strip() for k in CAMPOS_CSV}
                fila["estado"] = fila["estado"].upper()
                filas.append(fila)
    return filas


def escribir_mapeo(filas):
    MAPEO.parent.mkdir(parents=True, exist_ok=True)
    with MAPEO.open("w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, fieldnames=CAMPOS_CSV)
        w.writeheader()
        w.writerows(filas)


def plan_de_pruebas(filas):
    """(Clase, metodo) -> {'ca': set, 'rf': set}   segun las columnas ca/prueba del CSV."""
    plan = collections.defaultdict(lambda: {"ca": set(), "rf": set()})
    for fila in filas:
        for ref in [p.strip() for p in fila["prueba"].split(";") if p.strip()]:
            if "#" not in ref:
                continue
            clase, metodo = ref.split("#", 1)
            clave = (clase.strip(), metodo.strip())
            if fila["ca"].startswith("CA-"):
                plan[clave]["ca"].add(fila["ca"])
            elif fila["ca"].startswith("RF-"):
                plan[clave]["rf"].add(fila["ca"])
    return plan


# --------------------------------------------------------------------------- calculo
def construir(resultados):
    requisitos, escenarios = leer_srs()
    filas_csv = leer_mapeo()
    por_ca_csv = {f["ca"]: f for f in filas_csv if f["ca"].startswith("CA-")}
    plan = plan_de_pruebas(filas_csv)
    pruebas = leer_pruebas_java() + leer_pruebas_front()
    por_clave = {(p["clase"], p["metodo"]): p for p in pruebas}
    advertencias = collections.defaultdict(list)
    cas_srs = {ca for r in requisitos for ca in r["cas"]}

    # Asociacion CA -> pruebas: el plan del CSV manda sobre las etiquetas del codigo.
    ca_pruebas = collections.defaultdict(list)
    for p in pruebas:
        clave = (p["clase"], p["metodo"])
        efectivos = plan[clave]["ca"] if clave in plan else p["tags"]
        for ca in efectivos:
            ca_pruebas[ca].append(p)
        if clave not in plan:
            for t in p["incompletas"]:
                advertencias["Etiquetas incompletas (falta el numero de criterio, p. ej. CA-017 en lugar de CA-017-1)"].append(
                    f"`{p['clase']}#{p['metodo']}` usa `{t}`")
            for t in p["tags"]:
                if t not in cas_srs:
                    advertencias["Etiquetas que no existen en el SRS"].append(
                        f"`{p['clase']}#{p['metodo']}` usa `{t}`")
            if p["tipo"] == "java":
                mod_prueba = modulo_de_ruta(p["archivo"].relative_to(TESTS_BACK))
                for t in p["tags"]:
                    mod_ca = next((r["modulo"] for r in requisitos if t in r["cas"]), None)
                    if mod_prueba and mod_ca and mod_prueba != mod_ca:
                        advertencias["Etiquetas posiblemente erroneas (el criterio pertenece a otro modulo)"].append(
                            f"`{p['clase']}#{p['metodo']}` ({mod_prueba}) usa `{t}` ({mod_ca})")
    for clave in plan:
        if clave not in por_clave:
            advertencias["Pruebas del CSV que no existen en el codigo"].append(f"`{clave[0]}#{clave[1]}`")
        else:
            p = por_clave[clave]
            if p["tipo"] == "java":
                nuevo = set(plan[clave]["ca"])
                if p["tags"] != nuevo:
                    advertencias["Mapeo pendiente de aplicar al codigo (ejecuta `etiquetar --aplicar`)"].append(
                        f"`{clave[0]}#{clave[1]}`")

    filas = []
    for r in requisitos:
        for ca in r["cas"]:
            csv_fila = por_ca_csv.get(ca, {})
            est_csv = csv_fila.get("estado", "")
            asociadas = ca_pruebas.get(ca, [])
            res = [resultado_de(p, resultados) for p in asociadas]
            if est_csv in ("NO_IMPLEMENTADO", "RECORTADO"):
                estado = est_csv.replace("_", " ")
                if asociadas:
                    advertencias["CA marcados como no implementados pero con pruebas asociadas"].append(f"`{ca}`")
            elif asociadas and "FALLA" in res:
                estado = "FALLA"
            elif asociadas and est_csv == "PARCIAL":
                estado = "PARCIAL"
            elif asociadas and all(x == "PASA" for x in res):
                estado = "APROBADO"
            elif asociadas:
                estado = "ETIQUETADA"
            elif est_csv == "MANUAL":
                estado = "MANUAL"
                ev = csv_fila.get("evidencia", "")
                if not ev or not (RAIZ / ev).exists():
                    advertencias["CA verificados manualmente sin archivo de evidencia"].append(f"`{ca}` ({ev or 'sin ruta'})")
            elif est_csv == "PARCIAL":
                estado = "PARCIAL"
            else:
                estado = "PENDIENTE"
            filas.append(dict(
                modulo=r["modulo"], rf=r["rf"], pri=r["pri"], sprint=r["sprint"], cu=r["cu"], ca=ca,
                escenario=escenarios.get(ca, ""), estado=estado,
                pruebas=sorted({f"{p['clase'].replace('.java','')}#{p['metodo']}" for p in asociadas}),
                componente=csv_fila.get("componente", ""), evidencia=csv_fila.get("evidencia", ""),
                notas=csv_fila.get("notas", ""), responsable=RESPONSABLES.get(r["modulo"], ""),
            ))
    return requisitos, filas, advertencias


def estado_rf(estados):
    if all(e in CUBIERTOS for e in estados):
        return "COMPLETO"
    if all(e in ("NO IMPLEMENTADO", "RECORTADO") for e in estados):
        return "NO IMPLEMENTADO"
    if any(e in CUBIERTOS or e == "PARCIAL" for e in estados):
        return "PARCIAL"
    return "PENDIENTE"


def resumen(requisitos, filas):
    por_rf = collections.defaultdict(list)
    for f in filas:
        por_rf[f["rf"]].append(f["estado"])
    info = {r["rf"]: dict(modulo=r["modulo"], pri=r["pri"], est=estado_rf(por_rf[r["rf"]])) for r in requisitos}
    modulos = []
    for m in dict.fromkeys(r["modulo"] for r in requisitos):
        cas = [f for f in filas if f["modulo"] == m]
        rfs = [v for v in info.values() if v["modulo"] == m]
        cnt = collections.Counter(f["estado"] for f in cas)
        modulos.append(dict(
            modulo=m, rf=len(rfs), rf_ok=sum(v["est"] == "COMPLETO" for v in rfs), ca=len(cas),
            cubiertos=sum(cnt[e] for e in CUBIERTOS), aprobados=cnt["APROBADO"], etiquetados=cnt["ETIQUETADA"],
            manual=cnt["MANUAL"], parcial=cnt["PARCIAL"], falla=cnt["FALLA"], pendiente=cnt["PENDIENTE"],
            no_impl=cnt["NO IMPLEMENTADO"] + cnt["RECORTADO"]))
    return info, modulos


# --------------------------------------------------------------------------- salida
def pct(a, b):
    return f"{(100.0 * a / b):.1f} %" if b else "—"


def escribir_matriz(requisitos, filas, advertencias, info, modulos, con_resultados, autor, directorio):
    hoy = datetime.date.today().isoformat()
    tot_rf = len(requisitos)
    rf_ok = sum(v["est"] == "COMPLETO" for v in info.values())
    ms = [v for v in info.values() if v["pri"] in ("Must", "Should")]
    ms_ok = sum(v["est"] == "COMPLETO" for v in ms)
    must = [v for v in info.values() if v["pri"] == "Must"]
    must_ok = sum(v["est"] == "COMPLETO" for v in must)
    cas_ok = sum(1 for f in filas if f["estado"] in CUBIERTOS)
    o = []
    o += ["---", 'title: "Matriz de trazabilidad y resultados de pruebas"',
          'subtitle: "TechSupply ERP — RD-012 / RD-009"', f'author: "{autor}"', f'date: "{hoy}"',
          "lang: es", "toc: true", "---", ""]
    o += ["## Control de versiones", "",
          "| Versión | Fecha | Autor | Cambio |", "|---|---|---|---|",
          f"| 0.1 | {hoy} | {autor} | Generada con `scripts/trazabilidad.py` |", ""]
    o += ["## 1. Resumen", "",
          "Fuente de verdad: sección 11.3 del SRS (requisitos y criterios de aceptación), pruebas automatizadas "
          "etiquetadas con el ID del CA (SRS 10.1) y `docs/testing/mapeo-ca.csv` para estados, componentes y notas. "
          + ("Los resultados provienen de los reportes de Surefire." if con_resultados else
             "**No se leyeron reportes de ejecución:** los CA con prueba aparecen como ETIQUETADA hasta correr "
             "`mvn clean verify` y volver a generar la matriz."), "",
          f"- Requisitos funcionales: **{tot_rf}**; criterios de aceptación: **{len(filas)}**.",
          f"- RF con todos sus CA cubiertos: **{rf_ok} de {tot_rf} ({pct(rf_ok, tot_rf)})** "
          "(meta SRS 10.2: ≥ 90 %).",
          f"- Solo Must + Should: {ms_ok} de {len(ms)} ({pct(ms_ok, len(ms))}); solo Must: {must_ok} de {len(must)} ({pct(must_ok, len(must))}).",
          f"- CA cubiertos (aprobados, ejecución pendiente o verificación manual): {cas_ok} de {len(filas)} ({pct(cas_ok, len(filas))}).", ""]
    o += ["| Módulo | RF | RF completos | CA | Aprobados | Etiquetados* | Manual | Parcial | Falla | Pendiente | No impl. |",
          "|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|"]
    for m in modulos:
        o.append(f"| {m['modulo']} | {m['rf']} | {m['rf_ok']} | {m['ca']} | {m['aprobados']} | {m['etiquetados']} | "
                 f"{m['manual']} | {m['parcial']} | {m['falla']} | {m['pendiente']} | {m['no_impl']} |")
    o += ["", "\\* Etiquetado: tiene prueba automatizada, pero no se encontró su resultado de ejecución.", ""]
    o += ["## 2. Leyenda de estados", "",
          "| Estado | Significado |", "|---|---|",
          "| APROBADO | Existe prueba automatizada con el ID del CA y pasó en la última ejecución |",
          "| ETIQUETADA | Existe prueba con el ID, sin resultado de ejecución disponible |",
          "| MANUAL | Verificado a mano, con evidencia (captura o documento) |",
          "| PARCIAL | Hay una prueba relacionada, pero no reproduce el escenario del SRS |",
          "| FALLA | La prueba asociada falló |",
          "| PENDIENTE | Implementado o por implementar, sin prueba |",
          "| NO IMPLEMENTADO | La funcionalidad no existe (se documenta el motivo) |",
          "| RECORTADO | Recortado formalmente (SRS 9.3) |", ""]
    o += ["## 3. Matriz maestra", ""]
    for m in dict.fromkeys(r["modulo"] for r in requisitos):
        o += [f"### 3.{list(dict.fromkeys(r['modulo'] for r in requisitos)).index(m) + 1} {m}", "",
              f"Responsable: {RESPONSABLES.get(m, '—')}", "",
              "| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |",
              "|---|---|---|---|---|---|---|---|---|"]
        for r in [x for x in requisitos if x["modulo"] == m]:
            grupo = [f for f in filas if f["rf"] == r["rf"]]
            comp = "; ".join(dict.fromkeys(f["componente"] for f in grupo if f["componente"]))
            for i, f in enumerate(grupo):
                o.append("| " + " | ".join([
                    r["rf"] if i == 0 else "", r["pri"] if i == 0 else "", r["sprint"] if i == 0 else "",
                    r["cu"] if i == 0 else "", esc_md(comp) if i == 0 else "", f["ca"],
                    esc_md(recortar(f["escenario"])), esc_md("; ".join(f["pruebas"])) or "—", f["estado"]]) + " |")
        o.append("")
    if advertencias:
        o += ["## 4. Advertencias de calidad de la trazabilidad", ""]
        for titulo, items in advertencias.items():
            o += [f"**{titulo}**", ""] + [f"- {x}" for x in dict.fromkeys(items)] + [""]
    (directorio / "matriz-trazabilidad.md").write_text("\n".join(o) + "\n", encoding="utf-8")

    with (directorio / "matriz-trazabilidad.csv").open("w", encoding="utf-8-sig", newline="") as f:
        w = csv.writer(f)
        w.writerow(["modulo", "rf", "prioridad", "sprint", "caso_uso", "componente", "ca", "escenario",
                    "pruebas", "estado", "evidencia", "notas", "responsable"])
        for x in filas:
            w.writerow([x["modulo"], x["rf"], x["pri"], x["sprint"], x["cu"], x["componente"], x["ca"],
                        x["escenario"], "; ".join(x["pruebas"]), x["estado"], x["evidencia"], x["notas"],
                        x["responsable"]])

    p = ["---", 'title: "Pendientes de pruebas por responsable"', f'date: "{hoy}"', "lang: es", "---", "",
         "Criterios de aceptación que **no** están cubiertos, ordenados por prioridad (Must primero).", ""]
    responsables = list(dict.fromkeys(x["responsable"] for x in filas))
    for resp in responsables:
        pend = [x for x in filas if x["responsable"] == resp and x["estado"] not in CUBIERTOS]
        if not pend:
            continue
        pend.sort(key=lambda x: (ORDEN_PRI.get(x["pri"], 9), clave_ca(x["ca"])))
        p += [f"## {resp}", "", f"{len(pend)} criterios por cubrir.", "",
              "| Pri. | RF | CA | Estado | Qué falta |", "|---|---|---|---|---|"]
        for x in pend:
            p.append(f"| {x['pri']} | {x['rf']} | {x['ca']} | {x['estado']} | "
                     f"{esc_md(x['notas'] or recortar(x['escenario'], 110))} |")
        p.append("")
    (directorio / "pendientes-por-responsable.md").write_text("\n".join(p) + "\n", encoding="utf-8")


# --------------------------------------------------------------------------- etiquetar
def nuevo_display(viejo, ca_nuevos, rf_nuevos):
    m = RE_PREFIJO.match(viejo)
    cuerpo = m.group(2) if m else viejo
    tokens = RE_TOKEN.findall(m.group(1)) if m else []
    rf = sorted(rf_nuevos) if rf_nuevos else [t for t in tokens if t.startswith("RF-")]
    rn = [t for t in tokens if t.startswith(("RN-", "AR-"))]
    ca = sorted(ca_nuevos, key=clave_ca)
    prefijo = " / ".join(rf + ca + rn)
    return f"{prefijo}: {cuerpo}" if prefijo else cuerpo


def etiquetar(aplicar):
    filas = leer_mapeo()
    plan = plan_de_pruebas(filas)
    if not plan:
        sys.exit("El CSV no declara pruebas (columna 'prueba'). Nada que etiquetar.")
    por_archivo = collections.defaultdict(dict)
    for (clase, metodo), tokens in plan.items():
        por_archivo[clase][metodo] = tokens
    cambios = 0
    faltantes = []
    for archivo in sorted(TESTS_BACK.rglob("*.java")):
        if archivo.stem not in por_archivo:
            continue
        original = archivo.read_text(encoding="utf-8")
        lineas = original.splitlines(keepends=True)
        buffer = []  # (indice, texto)
        resultado = list(lineas)
        inserciones = []  # (indice_despues_de, texto)
        vistos = set()
        for i, linea in enumerate(lineas):
            s = linea.strip()
            m = RE_METODO.search(s)
            if m and not s.startswith(("//", "*")):
                metodo = m.group(1)
                anot = " ".join(t for _, t in buffer)
                if RE_ANOT_TEST.search(anot) and metodo in por_archivo[archivo.stem]:
                    vistos.add(metodo)
                    t = por_archivo[archivo.stem][metodo]
                    idx_disp = next((j for j, tx in buffer if "@DisplayName" in tx), None)
                    idx_test = next(j for j, tx in buffer if RE_ANOT_TEST.search(tx))
                    if idx_disp is not None:
                        d = RE_DISPLAY.search(lineas[idx_disp])
                        if d:
                            nuevo = nuevo_display(d.group(1), t["ca"], t["rf"])
                            resultado[idx_disp] = lineas[idx_disp][:d.start(1)] + nuevo + lineas[idx_disp][d.end(1):]
                        else:
                            print(f"  AVISO: @DisplayName en varias lineas en {archivo.name}#{metodo}; editalo a mano.")
                    else:
                        nuevo = nuevo_display(humanizar(metodo), t["ca"], t["rf"])
                        sangria = re.match(r"\s*", lineas[idx_test]).group(0)
                        inserciones.append((idx_test, f'{sangria}@DisplayName("{nuevo}")\n'))
                buffer = []
            elif s.startswith("@") or (buffer and s and not s.endswith(("{", ";", "}"))):
                buffer.append((i, s))
            elif s:
                buffer = []
        for metodo in set(por_archivo[archivo.stem]) - vistos:
            faltantes.append(f"{archivo.stem}#{metodo}")
        for idx, texto in sorted(inserciones, reverse=True):
            resultado.insert(idx + 1, texto)
        nuevo_texto = "".join(resultado)
        if inserciones and "import org.junit.jupiter.api.DisplayName;" not in nuevo_texto \
                and "import org.junit.jupiter.api.*;" not in nuevo_texto:
            nuevo_texto = re.sub(r"(import org\.junit\.jupiter\.api\.Test;)",
                                 r"import org.junit.jupiter.api.DisplayName;\n\1", nuevo_texto, count=1)
        if nuevo_texto != original:
            cambios += 1
            rel = archivo.relative_to(RAIZ)
            if aplicar:
                archivo.write_text(nuevo_texto, encoding="utf-8")
                print(f"  actualizado: {rel}")
            else:
                print("".join(difflib.unified_diff(original.splitlines(True), nuevo_texto.splitlines(True),
                                                   f"a/{rel}", f"b/{rel}", n=0)))
    clases_csv = set(por_archivo)
    clases_codigo = {a.stem for a in TESTS_BACK.rglob("*.java")}
    for c in sorted(clases_csv - clases_codigo):
        faltantes.append(f"{c}#*")
    if faltantes:
        print("\nPruebas del CSV que no se encontraron en el codigo:")
        for x in sorted(faltantes):
            print("  -", x)
    print(f"\n{cambios} archivo(s) {'modificados' if aplicar else 'con cambios pendientes (usa --aplicar)'}.")


# --------------------------------------------------------------------------- plantilla
def plantilla():
    requisitos, _ = leer_srs()
    filas = leer_mapeo()
    existentes = {f["ca"] for f in filas}
    nuevos = 0
    for r in requisitos:
        for ca in r["cas"]:
            if ca not in existentes:
                filas.append({"ca": ca, "estado": "", "prueba": "", "componente": "", "evidencia": "", "notas": ""})
                nuevos += 1
    escribir_mapeo(filas)
    print(f"Se agregaron {nuevos} fila(s) a {MAPEO.relative_to(RAIZ)} (total {len(filas)}).")


# --------------------------------------------------------------------------- main
def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd")
    m = sub.add_parser("matriz", help="genera la matriz y los pendientes")
    m.add_argument("--resultados", default=str(SUREFIRE), help="carpeta con TEST-*.xml de Surefire")
    m.add_argument("--autor", default="Equipo TechSupply ERP")
    m.add_argument("--salida", default=str(SALIDA))
    e = sub.add_parser("etiquetar", help="corrige/agrega etiquetas CA en @DisplayName segun el CSV")
    e.add_argument("--aplicar", action="store_true", help="escribe los cambios (por defecto solo muestra)")
    sub.add_parser("plantilla", help="agrega al CSV los CA que falten")
    args = ap.parse_args()
    if args.cmd == "etiquetar":
        return etiquetar(args.aplicar)
    if args.cmd == "plantilla":
        return plantilla()
    resultados_dir = getattr(args, "resultados", str(SUREFIRE))
    resultados = leer_resultados(resultados_dir)
    requisitos, filas, advertencias = construir(resultados)
    info, modulos = resumen(requisitos, filas)
    salida = Path(getattr(args, "salida", str(SALIDA)))
    salida.mkdir(parents=True, exist_ok=True)
    escribir_matriz(requisitos, filas, advertencias, info, modulos, resultados is not None,
                    getattr(args, "autor", "Equipo TechSupply ERP"), salida)
    rf_ok = sum(v["est"] == "COMPLETO" for v in info.values())
    cas_ok = sum(1 for f in filas if f["estado"] in CUBIERTOS)
    print(f"Matriz generada en {salida}")
    print(f"  RF con todos sus CA cubiertos: {rf_ok}/{len(requisitos)} ({pct(rf_ok, len(requisitos))})")
    print(f"  CA cubiertos: {cas_ok}/{len(filas)} ({pct(cas_ok, len(filas))})")
    print("  Resultados de ejecucion: " + ("leidos de Surefire" if resultados else
          "no disponibles (corre `mvn clean verify` y repite)"))
    for t, items in advertencias.items():
        print(f"  ! {t}: {len(set(items))}")


if __name__ == "__main__":
    main()
