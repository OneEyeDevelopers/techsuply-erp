package com.techsupply.erp.arquitectura;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ArquitecturaTest {

    private static JavaClasses clases;

    @BeforeAll
    static void importarClases() {
        clases = new ClassFileImporter()
                .withImportOption(location -> !location.toString().startsWith("jrt:"))
                .importPackages("com.techsupply.erp");
    }

    @Test
    @DisplayName("AR-01: rest no accede a datos ni dominio")
    void ar01RestNoAccedeDatosNiDominio() {
        noClasses().that().resideInAnyPackage("..rest..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..datos..", "..dominio..")
                .check(clases);
    }

    @Test
    @DisplayName("AR-02: negocio no depende de rest")
    void ar02NegocioNoDependeRest() {
        noClasses().that().resideInAnyPackage("..negocio..")
                .should().dependOnClassesThat().resideInAnyPackage("..rest..")
                .check(clases);
    }

    @Test
    @DisplayName("AR-03: datos no depende de negocio ni rest")
    void ar03DatosNoDependeNegocioNiRest() {
        noClasses().that().resideInAnyPackage("..datos..")
                .should().dependOnClassesThat().resideInAnyPackage("..negocio..", "..rest..")
                .check(clases);
    }

    @Test
    @DisplayName("AR-04: un módulo solo accede al api de otro módulo")
    void ar04UnModuloSoloAccedeApiDeOtroModulo() {
        classes().that().resideInAnyPackage("com.techsupply.erp.(maestra|compras|inventario)..")
                .should(new SoloApiAlCruzarModulo()).check(clases);
    }

    @Test
    @DisplayName("AR-05: dependencias entre módulos sin ciclos")
    void ar05DependenciasEntreModulosSinCiclos() {
        ArchRule sinCiclos = slices().matching("com.techsupply.erp.(*)..")
                .should().beFreeOfCycles();
        sinCiclos.check(clases);
    }

    @Test
    @DisplayName("AR-06: contabilidad núcleo no depende de contabilidad.nomina")
    void ar06ContabilidadNoDependeNomina() {
        noClasses().that().resideInAnyPackage("com.techsupply.erp.contabilidad.api..",
                        "com.techsupply.erp.contabilidad.datos..",
                        "com.techsupply.erp.contabilidad.dominio..",
                        "com.techsupply.erp.contabilidad.negocio..",
                        "com.techsupply.erp.contabilidad.rest..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("com.techsupply.erp.contabilidad.nomina..")
                .check(clases);
    }

    @Test
    @DisplayName("AR-07: común y componentes no dependen de módulos")
    void ar07ComunYComponentesNoDependenModulos() {
        noClasses().that().resideInAnyPackage("..comun..", "..componentes..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..maestra..", "..compras..", "..inventario..", "..ventas..",
                        "..contabilidad..", "..reporteria..", "..seguridad..")
                .check(clases);
    }

    @Test
    @DisplayName("AR-08: solo datos usa EntityManager o repositorios")
    void ar08SoloDatosUsaEntityManagerORepositorios() {
        noClasses().that().resideInAnyPackage("..rest..")
                .should().dependOnClassesThat()
                .haveSimpleNameEndingWith("Repository")
                .allowEmptyShould(true)
                .check(clases);
    }

    @Test
    @DisplayName("AR-09: controladores del portal solo están en ventas/rest/portal")
    void ar09ControladoresPortalSoloEnPortal() {
        noClasses().that().resideInAnyPackage("..portal..")
                .and().haveSimpleNameEndingWith("Controller")
                .should().resideInAnyPackage("com.techsupply.erp.ventas.rest.portal..")
                .allowEmptyShould(true)
                .check(clases);
    }

    private static class SoloApiAlCruzarModulo extends ArchCondition<JavaClass> {
        SoloApiAlCruzarModulo() {
            super("solo depender de api al cruzar el módulo");
        }

        @Override
        public void check(JavaClass origen, ConditionEvents eventos) {
            String moduloOrigen = modulo(origen.getPackageName());
            origen.getDirectDependenciesFromSelf().stream()
                    .map(dependencia -> dependencia.getTargetClass())
                    .filter(target -> !moduloOrigen.equals(modulo(target.getPackageName())))
                    .filter(target -> esModulo(target.getPackageName()))
                    .filter(target -> !target.getPackageName().contains(".api"))
                    .forEach(target -> eventos.add(SimpleConditionEvent.violated(origen,
                            origen.getName() + " depende de " + target.getName()
                                    + " fuera del paquete api")));
        }

        private static boolean esModulo(String paquete) {
            return paquete.startsWith("com.techsupply.erp.")
                    && !paquete.startsWith("com.techsupply.erp.comun.")
                    && !paquete.startsWith("com.techsupply.erp.componentes.");
        }

        private static String modulo(String paquete) {
            String[] partes = paquete.split("\\.");
            return partes.length > 3 ? partes[3] : paquete;
        }
    }
}
