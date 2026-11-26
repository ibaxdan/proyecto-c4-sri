import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import {
  AntLicenciaResponse,
  ContribuyenteResponse,
  VehiculoMatriculaResponse,
} from './models/consulta.models';
import { ConsultaService } from './services/consulta.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  private readonly fb = inject(FormBuilder);
  private readonly consultaService = inject(ConsultaService);

  readonly personaForm = this.fb.nonNullable.group({
    correo: ['', [Validators.required, Validators.email]],
    ruc: ['', [Validators.required, Validators.pattern(/^\d{13}$/)]],
  });

  readonly vehiculoForm = this.fb.nonNullable.group({
    placa: ['', [Validators.required, Validators.pattern(/^[A-Za-z]{2,3}\d{3,4}$/)]],
  });

  cargandoContribuyente = false;
  cargandoAnt = false;
  cargandoVehiculo = false;

  errorContribuyente: string | null = null;
  errorAnt: string | null = null;
  errorVehiculo: string | null = null;

  contribuyente: ContribuyenteResponse | null = null;
  licenciaAnt: AntLicenciaResponse | null = null;
  vehiculoResultado: VehiculoMatriculaResponse | null = null;

  get vehiculoHabilitado(): boolean {
    return Boolean(
      this.contribuyente?.existeContribuyente && this.contribuyente?.esPersonaNatural
    );
  }

  consultarPersona(): void {
    this.errorContribuyente = null;
    this.errorAnt = null;
    this.errorVehiculo = null;
    this.vehiculoResultado = null;

    if (this.personaForm.invalid) {
      this.personaForm.markAllAsTouched();
      return;
    }

    const ruc = this.personaForm.controls.ruc.value.trim();
    this.cargandoContribuyente = true;
    this.contribuyente = null;
    this.licenciaAnt = null;

    this.consultaService
      .consultarContribuyente(ruc)
      .pipe(finalize(() => (this.cargandoContribuyente = false)))
      .subscribe({
        next: (res) => {
          this.contribuyente = res;
          if (res.existeContribuyente && res.esPersonaNatural) {
            this.consultarPuntosAnt(res.cedula);
          }
        },
        error: (err) => {
          this.errorContribuyente =
            err?.error?.mensaje ||
            'No se pudo consultar el servicio del SRI. Verifica que el backend este activo.';
        },
      });
  }

  private consultarPuntosAnt(cedula: string): void {
    this.cargandoAnt = true;
    this.errorAnt = null;

    this.consultaService
      .consultarLicenciaAnt(cedula)
      .pipe(finalize(() => (this.cargandoAnt = false)))
      .subscribe({
        next: (res) => {
          this.licenciaAnt = res;
        },
        error: (err) => {
          this.errorAnt =
            err?.error?.mensaje || 'No se pudo consultar el servicio de puntos de la ANT.';
        },
      });
  }

  consultarVehiculo(): void {
    this.errorVehiculo = null;

    if (!this.vehiculoHabilitado) {
      return;
    }

    if (this.vehiculoForm.invalid) {
      this.vehiculoForm.markAllAsTouched();
      return;
    }

    const placa = this.vehiculoForm.controls.placa.value.trim().toUpperCase();
    this.vehiculoForm.controls.placa.setValue(placa);
    this.cargandoVehiculo = true;
    this.vehiculoResultado = null;

    this.consultaService
      .consultarVehiculo(placa)
      .pipe(finalize(() => (this.cargandoVehiculo = false)))
      .subscribe({
        next: (res) => {
          this.vehiculoResultado = res;
        },
        error: (err) => {
          this.errorVehiculo =
            err?.error?.mensaje || 'No se pudo consultar la informacion vehicular del SRI.';
        },
      });
  }

  limpiarTodo(): void {
    this.personaForm.reset({ correo: '', ruc: '' });
    this.vehiculoForm.reset({ placa: '' });
    this.contribuyente = null;
    this.licenciaAnt = null;
    this.vehiculoResultado = null;
    this.errorContribuyente = null;
    this.errorAnt = null;
    this.errorVehiculo = null;
  }
}
