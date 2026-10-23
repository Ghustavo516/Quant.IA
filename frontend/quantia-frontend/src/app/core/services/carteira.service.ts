import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {CarteiraRequestDto} from '../models/vo/carteira.request.dto';
import {Observable} from 'rxjs';
import {CarteiraResponseDto} from '../models/vo/carteira.response.dto';
import {environment} from '../../../environments/environment';

@Injectable({ providedIn: 'root'})
export class CarteiraService {

  private readonly url = `${environment.coreApiUrl}/carteiras`;

  constructor(private http: HttpClient) {}

  //Criar um interceptor para informar as credenciais de autenticação ao ms-core
  //Criar um abstract de BaseService para precisar repetir em todo service essa estrutura de endpoints


  getById(id: number): Observable<CarteiraResponseDto>{
    return this.http.get<CarteiraResponseDto>(`${this.url}/${id}`);
  }

  list(): Observable<CarteiraResponseDto[]>{
    return this.http.get<CarteiraResponseDto[]>(`${this.url}`)
  }

  create(request: CarteiraRequestDto): Observable<CarteiraResponseDto>{
    return this.http.post<CarteiraResponseDto>(this.url, request);
  }

  delete(id: number): Observable<void>{
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
