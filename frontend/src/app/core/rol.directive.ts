import { Directive, Input, TemplateRef, ViewContainerRef, inject } from '@angular/core';
import { AuthService } from './auth.service';

/**
 * Renderiza el elemento solo si el usuario tiene alguno de los roles indicados.
 * Uso: <button *rol="['ADMIN','COMPRAS']">…</button>
 */
@Directive({ selector: '[rol]', standalone: true })
export class RolDirective {
  private readonly templateRef = inject(TemplateRef<unknown>);
  private readonly viewContainer = inject(ViewContainerRef);
  private readonly auth = inject(AuthService);
  private visible: boolean | null = null;

  @Input('rol') set rol(roles: string | string[]) {
    const lista = Array.isArray(roles) ? roles : [roles];
    const mostrar = this.auth.tieneAlgunRol(lista);
    if (mostrar !== this.visible) {
      this.visible = mostrar;
      if (mostrar) {
        this.viewContainer.createEmbeddedView(this.templateRef);
      } else {
        this.viewContainer.clear();
      }
    }
  }
}
