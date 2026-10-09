import {Inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {CarteiraRequestDto} from '../models/vo/carteira.request.dto';
import {Observable} from 'rxjs';
import {CarteiraResponseDto} from '../models/vo/carteira.response.dto';
import {environment} from '../../../environments/environment';

@Injectable({ providedIn: 'root'})
export class CarteiraService {

  private readonly url = `${environment.coreApiUrl}/carteiras`;

  constructor(private http: HttpClient) {}

  getById(id: number): Observable<CarteiraResponseDto>{
    return this.http.get<CarteiraResponseDto>(`${this.url}/${id}`);
  }

  list(): Observable<CarteiraResponseDto[]>{
    return this.http.get<CarteiraResponseDto[]>(`${this.url}`)
  }

  create(request: CarteiraRequestDto): Observable<CarteiraResponseDto>{
    return this.http.post(`${this.url}`, request)
  }

  delete(id: number): Observable<CarteiraResponseDto>{
    return this.http.delete(`${this.url}/${id}`)
  }
}
