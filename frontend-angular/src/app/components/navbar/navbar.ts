import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar navbar-expand navbar-dark bg-primary shadow-sm">
      <div class="container">
        <a class="navbar-brand fw-semibold" routerLink="/">🏦 Banque ENSET</a>
        <ul class="navbar-nav">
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
})
export class Navbar {}
