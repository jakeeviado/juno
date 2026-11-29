import { Component, signal, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { form, FormField } from '@angular/forms/signals';
import { AuthService } from '../../core/auth/auth.service';

interface LoginData {
  username: string;
  password: string;
}

function loginErrorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) return 'Cannot reach the server.';
    if (err.status === 401) return 'Invalid username or password.';
    if (err.status === 429) return 'Too many attempts. Try again shortly.';
    return err.error?.error?.message ?? 'Login failed.';
  }
  return 'Login failed.';
}

@Component({
  selector: 'app-login',
  imports: [FormField],
  templateUrl: './login.html',
})
export class Login {
  private router = inject(Router);
  private auth = inject(AuthService);

  loginModel = signal<LoginData>({
    username: '',
    password: ''
  });

  loginForm = form(this.loginModel);

  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);

  onSubmit(event: Event) {
    event.preventDefault();
    if (this.submitting()) return;

    const { username, password } = this.loginModel();
    if (!username.trim() || !password) {
      this.error.set('Username and password are required.');
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    this.auth.login({ username: username.trim(), password }).subscribe({
      next: () => this.router.navigateByUrl('/main/home'),
      error: (err: unknown) => {
        this.error.set(loginErrorMessage(err));
        this.submitting.set(false);
      },
    });
  }
}
