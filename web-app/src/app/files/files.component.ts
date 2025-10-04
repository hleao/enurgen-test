import { Component, EventEmitter, Output } from '@angular/core';
import { DragDropUploadComponent } from '../common/drag-drop-upload/drag-drop-upload.component';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { HttpClientModule } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatGridListModule } from '@angular/material/grid-list';import { MeasurementImportService } from './files.service';
import { MeasurementImport } from './file';

@Component({
  selector: 'app-files',
  standalone: true,
  imports: [DragDropUploadComponent, CommonModule,    MatIconModule, MatButtonModule, HttpClientModule,  MatCardModule, MatGridListModule],
  templateUrl: './files.component.html',
  styleUrl: './files.component.css'
})
export class FilesComponent {

  uploading: boolean = false;

  @Output() filesSelected = new EventEmitter<File[]>();
  @Output() uploadComplete = new EventEmitter<void>();

  imports: MeasurementImport[] = [];

  constructor(private importService: MeasurementImportService) {}

  ngOnInit() {
    this.importService.getAll().subscribe(data => {
      this.imports = data;
      console.log(this.imports);
      
    });
  }

  onFilesSelected($event: File[]) {
    const file = $event[0];
    this.importService.upload(file);
  }

}
