import { Routes } from '@angular/router';
import { FilesComponent } from './files/files.component';
import { uploadsResolver } from './files/files.resolver';

export const routes: Routes = [
  {
    path: 'files', component: FilesComponent,
    resolve: {
      uploadsResolved: uploadsResolver
    }
  },
  { path: '', redirectTo: 'files', pathMatch: 'full' },
];
