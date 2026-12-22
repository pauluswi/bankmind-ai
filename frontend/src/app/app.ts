import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  protected readonly auth = inject(AuthService);
  protected username = 'john.cs';
  protected password = 'demo123';
  protected error = '';

  protected login(): void {
    this.error = '';
    this.auth.login(this.username, this.password).subscribe({
      error: () => this.error = 'Invalid demo credentials.'
    });
  }

  protected logout(): void {
    this.auth.logout();
  }
}
