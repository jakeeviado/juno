import { Component, signal, inject } from '@angular/core';
import { Router } from '@angular/router';
import { form, FormField } from '@angular/forms/signals';

interface LoginData {
  username: string;
  password: string;
}

@Component({
  selector: 'app-login',
  imports: [FormField],
  templateUrl: './login.html',
})
export class Login {
  private router = inject(Router);

  loginModel = signal<LoginData>({
    username: '',
    password: ''
  });

  loginForm = form(this.loginModel);

  onSubmit(event: Event) {
    event.preventDefault();
    const credentials = this.loginModel();
    console.log('Logging in with:', credentials);

    // Navigate to main layout after login
    this.router.navigate(['/main/home']);
  }
}
