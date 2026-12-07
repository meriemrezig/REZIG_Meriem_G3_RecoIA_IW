import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { CatalogService } from '../../core/api/catalog.service';
import { AuthService } from '../../core/auth/auth.service';
import { loader } from '../../core/loader';
import { FormationCard } from '../../shared/formation-card';
import { StateView } from '../../shared/state-view';

@Component({
  selector: 'app-home-page',
  imports: [RouterLink, MatButtonModule, FormationCard, StateView],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class HomePage {
  private readonly catalog = inject(CatalogService);
  protected readonly auth = inject(AuthService);
  protected readonly highlights = loader(() => this.catalog.highlights());

  constructor() {
    this.highlights.load();
  }
}
