import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {LoginResponseVO} from '../models/vo/login.response.vo';
import {environment} from '../../../environments/environment';
import {LoginRequestDto} from '../models/vo/login.request.dto';
import {RegisterRequestDto} from '../models/vo/register.request.dto';
import {RegisterResponseDto} from '../models/vo/register.response.dto';

@Injectable({ providedIn: 'root' })
export class AuthService {

  constructor(private http: HttpClient) {}

  login(user: string, password: string): Observable<LoginResponseVO> {
    const request = new LoginRequestDto(user, password);
    return this.http.post<LoginResponseVO>(`${environment.authApiUrl}/login`, request);
  }

  register(request: RegisterRequestDto): Observable<RegisterResponseDto>{
    return this.http.post<RegisterResponseDto>(`${environment.authApiUrl}/register`, request)
  }
}
