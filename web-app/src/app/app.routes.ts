import { Routes } from '@angular/router';
import { FilesComponent } from './files/files.component';

export const routes: Routes = [
  { path: 'files', component: FilesComponent },
  { path: '', redirectTo: 'files', pathMatch: 'full' },
];
