package com.techsupply.erp.arquitectura;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

public class ArquitecturaTest {

    private static final ArchRule COMUN_NO_DEPENDE_DE_MODULOS = noClasses()
            .that().resideInAnyPackage("..comun..", "..componentes..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                    "..maestra..", "..compras..", "..inventario..", "..ventas..",
                    "..contabilidad..", "..reporteria..", "..seguridad..");

    @Test
    void comunNoDependeDeModulos() {
        JavaClasses clases = new ClassFileImporter().importPackages("com.techsupply.erp");
        COMUN_NO_DEPENDE_DE_MODULOS.check(clases);
    }
}
