import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {LoginResponseVO} from '../models/vo/login.response.vo';
import {environment} from '../../../environments/environment';
import {LoginRequestDto} from '../models/vo/login.request.dto';

@Injectable({ providedIn: 'root' })
export class AuthService {

  constructor(private http: HttpClient) {}

  login(user: string, password: string): Observable<LoginResponseVO> {
    const request = new LoginRequestDto(user, password);
    let response = this.http.post<LoginResponseVO>(`${environment.apiUrl}/login`, request);
    return response;
  }
}
