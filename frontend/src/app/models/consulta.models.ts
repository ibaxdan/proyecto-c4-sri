export interface ContribuyenteResponse {
  numeroRuc: string;
  cedula: string;
  existeContribuyente: boolean;
  esPersonaNatural: boolean;
  razonSocial: string | null;
  nombreComercial: string | null;
  tipoContribuyente: string | null;
  estadoContribuyente: string | null;
  actividadEconomicaPrincipal: string | null;
  categoria: string | null;
  mensaje: string;
  rawData?: Record<string, unknown> | null;
}

export interface AntLicenciaResponse {
  cedula: string;
  puntos: number | null;
  nombre: string | null;
  origen: 'ANT_EN_VIVO' | 'CACHE_REDIS_FALLBACK' | 'NO_DISPONIBLE' | string;
  desdeCache: boolean;
  disponible: boolean;
  mensaje: string;
  fechaConsulta: string;
}

export interface VehiculoResponse {
  codigoVehiculo: string | null;
  numeroPlaca: string | null;
  numeroCamvCpn: string | null;
  marca: string | null;
  modelo: string | null;
  anioModelo: string | null;
  cilindraje: string | null;
  clase: string | null;
  servicio: string | null;
  color: string | null;
  paisFabricacion: string | null;
  ultimoAnioPagado: string | null;
  rawData?: Record<string, unknown> | null;
}

export interface RubroMatriculaDto {
  codigoRubro: string | null;
  descripcionRubro: string | null;
  tipoComponente: string | null;
  anioDesde: string | null;
  anioHasta: string | null;
  valorRubro: number;
}

export interface VehiculoMatriculaResponse {
  placa: string;
  existePlaca: boolean;
  vehiculo: VehiculoResponse | null;
  rubros: RubroMatriculaDto[];
  totalPagar: number;
  mensaje: string;
}
