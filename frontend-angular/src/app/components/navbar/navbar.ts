import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar navbar-expand navbar-dark bank-navbar">
      <div class="container">
        <a class="navbar-brand d-flex align-items-center gap-2" routerLink="/">
          <span class="brand-logo">B</span>
          <span>
            <span class="fw-bold">Banque</span> <span class="brand-accent">ENSET</span>
          </span>
        </a>
        <ul class="navbar-nav gap-1">
          <li class="nav-item">
            <a class="nav-link" routerLink="/beneficiaires" routerLinkActive="active">Bénéficiaires</a>
          </li>
          <li class="nav-item">
            <a class="nav-link" routerLink="/virements" routerLinkActive="active">Virements</a>
          </li>
          <li class="nav-item">
            <a class="nav-link" routerLink="/assistant" routerLinkActive="active">Assistant IA</a>
          </li>
        </ul>
      </div>
    </nav>
  `,
  styles: `
    .bank-navbar {
      background: linear-gradient(90deg, #0b1f3a 0%, #16365f 100%);
      box-shadow: 0 4px 20px rgba(11, 31, 58, 0.25);
      padding: 0.8rem 0;
    }
    .brand-logo {
      width: 36px;
      height: 36px;
      border-radius: 10px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      font-weight: 800;
      color: #0b1f3a;
      background: linear-gradient(135deg, #34d399, #10b981);
    }
    .brand-accent {
      color: #34d399;
      font-weight: 700;
    }
    .nav-link {
      border-radius: 2rem;
      padding: 0.45rem 1rem !important;
      color: rgba(255, 255, 255, 0.75) !important;
      transition: background 0.2s, color 0.2s;
    }
    .nav-link:hover {
      color: #fff !important;
      background: rgba(255, 255, 255, 0.08);
    }
    .nav-link.active {
      color: #0b1f3a !important;
      background: #34d399;
      font-weight: 600;
    }
  `,
})
export class Navbar {}
