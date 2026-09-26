import { HttpErrorResponse } from '@angular/common/http';
import { Component, signal } from '@angular/core';
import {
  FormControl,
  FormGroup,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import {LoginResponseVO} from '../../core/models/vo/login.response.vo';

@Component({
  selector: 'auth-component',
  imports: [ReactiveFormsModule],
  templateUrl: './auth.component.html',
  styleUrl: './auth.component.scss',
  standalone: true,
})
export class AuthComponent {
  protected readonly showPassword = signal(false);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly loginForm: FormGroup<{
    email: FormControl<string>;
    password: FormControl<string>;
    remember: FormControl<boolean>;
  }>;

  constructor(
    private readonly formBuilder: NonNullableFormBuilder,
    private readonly router: Router,
    private readonly authService: AuthService,
  ) {
    this.loginForm = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      remember: [true],
    });
  }

  protected togglePassword(): void {
    this.showPassword.update((visible) => !visible);
  }

  protected submit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    if (this.loading()) {
      return;
    }

    const { email, password, remember } = this.loginForm.getRawValue();

    this.loading.set(true);
    this.errorMessage.set('');

    this.authService
      .login(email.trim(), password)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (response: LoginResponseVO) => {
          const storage = remember ? localStorage : sessionStorage;
          const storageKeys = [
            'accessToken',
            'refreshToken',
            'expiresAt',
            'username',
            'userId',
            'roleEnum',
          ];

          storageKeys.forEach((key) => {
            localStorage.removeItem(key);
            sessionStorage.removeItem(key);
          });

          storage.setItem('accessToken', response.accessToken);
          storage.setItem('refreshToken', response.refreshToken);
          storage.setItem('expiresAt', response.expiresAt);
          storage.setItem('username', response.username);
          storage.setItem('userId', response.userId);
          storage.setItem('roleEnum', String(response.roleEnum));

          void this.router.navigate(['/dashboard']);
        },
        error: (error: HttpErrorResponse) => {

          console.log('http status', error.status);

          if (error.status === 0) {
            this.errorMessage.set('Não foi possível conectar ao servidor. Tente novamente.');
            return;
          }

          if (error.status === 400 || error.status === 401) {
            this.errorMessage.set('E-mail ou senha inválidos.');
            return;
          }

          this.errorMessage.set('Ocorreu um erro ao entrar. Tente novamente mais tarde.');
        },
      });
  }
}
