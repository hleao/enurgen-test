import { Component, ElementRef, EventEmitter, Output, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-drag-drop-upload',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatButtonModule],
  template: `
    <div
      class="dropzone"
      (dragover)="onDragOver($event)"
      (dragleave)="onDragLeave($event)"
      (drop)="onDrop($event)"
      [class.dragging]="isDragging"
      (click)="fileInput.click()"
    >
      <mat-icon>cloud_upload</mat-icon>
      <p>Drag & Drop file here or click to select</p>
      <input type="file" multiple (change)="onFileSelect($event)" hidden #fileInput />
      <button mat-raised-button color="primary" (click)="fileInput.click(); $event.stopPropagation();">
        Select File
      </button>
    </div>
  `,
  styles: [`
    .dropzone {
      border: 2px dashed #1976d2;
      border-radius: 12px;
      padding: 40px;
      text-align: center;
      color: #1976d2;
      cursor: pointer;
      transition: background-color 0.2s;
      margin-top: 20px;
      position: relative;
    }
    .dropzone.dragging {
      background-color: rgba(25, 118, 210, 0.1);
    }
    .dropzone mat-icon {
      font-size: 70px;
      height: 70px;
      width: 70px;  
    }
    .dropzone p {
      margin: 10px 0;
    }
    button {
      margin-top: 10px;
    }
  `]
})
export class DragDropUploadComponent {
  isDragging = false;

  @Output() filesSelected = new EventEmitter<File[]>();
  @ViewChild("fileInput") fileInput!: ElementRef<HTMLInputElement>;

  onDragOver(event: DragEvent) {
    event.preventDefault();
    this.isDragging = true;
  }

  onDragLeave(event: DragEvent) {
    event.preventDefault();
    this.isDragging = false;
  }

  onDrop(event: DragEvent) {
    event.preventDefault();
    this.isDragging = false;
    if (event.dataTransfer?.files) {
      this.emitFiles(event.dataTransfer.files);
    }
  }

  onFileSelect(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files) {
      this.emitFiles(input.files);
      input.value = '';
    }
  }

  private emitFiles(fileList: FileList) {
    const files: File[] = [];
    for (let i = 0; i < fileList.length; i++) {
      files.push(fileList.item(i)!);
    }
    this.filesSelected.emit(files);
  }

  openFileDialog() {
    this.fileInput.nativeElement.click();
  }
}
