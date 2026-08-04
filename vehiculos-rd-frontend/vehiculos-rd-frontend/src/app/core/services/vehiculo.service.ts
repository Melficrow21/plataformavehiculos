import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Vehiculo {
  id: string;
  marca: string;
  modelo: string;
  anio: number;
  kilometraje: number;
  precio: number;
  provincia: string;
  estado: string;
}

@Injectable({ providedIn: 'root' })
export class VehiculoService {
  private readonly apiUrl = '/api/vehiculos';

  constructor(private http: HttpClient) {}

  listar(filtros?: Record<string, string>): Observable<Vehiculo[]> {
    return this.http.get<Vehiculo[]>(this.apiUrl, { params: filtros });
  }

  obtener(id: string): Observable<Vehiculo> {
    return this.http.get<Vehiculo>(`${this.apiUrl}/${id}`);
  }

  // TODO: crear(), editar(), eliminar(), subirImagenes()
}
