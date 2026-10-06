import {Component, signal} from '@angular/core';
import {AuthService} from '../../core/services/auth.service';
import {FormControl, FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {RegisterRequestDto} from '../../core/models/vo/register.request.dto';
import {finalize} from 'rxjs';
import {HttpErrorResponse} from '@angular/common/http';
import {RegisterResponseDto} from '../../core/models/vo/register.response.dto';

@Component({
  selector: 'registration-component',
  templateUrl: "./registration.component.html",
  styleUrl: "./registration.component.scss",
  imports: [
    ReactiveFormsModule
  ],
  standalone: true
})
export class RegistrationComponent{

  protected readonly showPassword = signal(false);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly registerForm: FormGroup<{
    name: FormControl<string>;
    username: FormControl<string>;
    email: FormControl<string>;
    password: FormControl<string>;
    confirmationPassword: FormControl<string>;
    termCondition: FormControl<boolean>;
  }>;

  constructor(private readonly formBuilder: NonNullableFormBuilder,
              private readonly router: Router,
              private readonly authService: AuthService) {

    this.registerForm = this.formBuilder.group({
      name: ['', [Validators.required, Validators.nullValidator]],
      username: ['', [Validators.required, Validators.nullValidator]],
      email: ['', [Validators.required, Validators.email]],
      password:[ '', [Validators.required, Validators.minLength(6)]],
      confirmationPassword:[ '', [Validators.required, Validators.minLength(6)]],
      termCondition: [false]
    }, {
      validators: form =>
        form.get('password')?.value === form.get('confirmationPassword')?.value ? null : {passwordMismatch: true}
    });
  }

  protected submit(): void{

    if(this.registerForm.invalid){
      this.registerForm.markAllAsTouched();
      return;
    }

    const { name, username, email, password, termCondition } = this.registerForm.getRawValue();
    this.loading.set(true);
    this.errorMessage.set('');

    let request: RegisterRequestDto = new RegisterRequestDto(username, name, password, email);
    this.authService.register(request)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (response: RegisterResponseDto) => {
          this.router.navigate(['/login'])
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
      })
  }
}
