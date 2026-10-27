import {Injectable} from '@angular/core';
import {environment} from '../../../environments/environment';
import {HttpClient} from '@angular/common/http';
import {AtivoRequestDTO} from '../models/vo/ativo.request.dto';
import {Observable} from 'rxjs';
import {AtivoResponseDto} from '../models/vo/ativo.response.dto';

@Injectable({ providedIn: 'root'})
export class AtivoService{

  private readonly url = `${environment.coreApiUrl}/ativos`;

  constructor(private http: HttpClient) {}

  create(request: AtivoRequestDTO): Observable<AtivoResponseDto>{
    return this.http.post<AtivoResponseDto>(this.url, request);
  }

  update(id: number, request: AtivoRequestDTO): Observable<AtivoResponseDto>{
    return this.http.put<AtivoResponseDto>(`${this.url}/${id}`, request);
  }
}
