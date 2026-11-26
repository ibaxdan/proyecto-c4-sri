import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AntLicenciaResponse,
  ContribuyenteResponse,
  VehiculoMatriculaResponse,
} from '../models/consulta.models';

@Injectable({
  providedIn: 'root',
})
export class ConsultaService {
  private readonly http = inject(HttpClient);
  private readonly apiBase = 'http://localhost:8080/api';

  consultarContribuyente(ruc: string): Observable<ContribuyenteResponse> {
    return this.http.get<ContribuyenteResponse>(
      `${this.apiBase}/sri/contribuyente/${encodeURIComponent(ruc.trim())}`
    );
  }

  consultarLicenciaAnt(cedula: string): Observable<AntLicenciaResponse> {
    return this.http.get<AntLicenciaResponse>(
      `${this.apiBase}/ant/licencia/${encodeURIComponent(cedula.trim())}`
    );
  }

  consultarVehiculo(placa: string): Observable<VehiculoMatriculaResponse> {
    return this.http.get<VehiculoMatriculaResponse>(
      `${this.apiBase}/sri/vehiculo/${encodeURIComponent(placa.trim().toUpperCase())}`
    );
  }
}
