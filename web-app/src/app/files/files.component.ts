import { Component, EventEmitter, importProvidersFrom, Output, ViewChild } from '@angular/core';
import { DragDropUploadComponent } from '../common/drag-drop-upload/drag-drop-upload.component';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { HttpClientModule, HttpEvent, HttpEventType } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { Upload, PendingUpload } from './file';
import { SnackbarMessageComponent } from '../common/snackbar-message/snackbar-message.component';
import { MatToolbarModule } from '@angular/material/toolbar';
import { TimeagoModule } from 'ngx-timeago';
import { FilesService } from './files.service';
import { ActivatedRoute } from '@angular/router';
import { UploadsResolved } from './files.resolver';

/**
 * Component to handle file uploads and display the list of uploaded file
 */
@Component({
  selector: 'app-files',
  standalone: true,
  imports: [TimeagoModule, MatToolbarModule, MatSnackBarModule, DragDropUploadComponent, CommonModule, MatIconModule, MatButtonModule, HttpClientModule, MatCardModule, MatGridListModule],
  templateUrl: './files.component.html',
  styleUrl: './files.component.css'
})
export class FilesComponent {

  @ViewChild('uploader') uploaderComponent!: DragDropUploadComponent;

  /**
   * Lists to hold completed uploads
   */
  uploadsList: Upload[] = [];

  /**
   * Lists to hold uploads in progress
   */
  pendingUploadsList: PendingUpload[] = [];

  constructor(private filesService: FilesService,
    private snackBar: MatSnackBar,
    private route: ActivatedRoute) {
      
    // uploadsResolved contains either the list of uploads, pre-loaded by the router,
    // or an error message if loading from server failed
    const uploadsResolved: UploadsResolved = this.route.snapshot.data['uploadsResolved'];

    if (uploadsResolved.error) {
      this.showErrorMessage("Failed to load file uploads");
      return;
    }

    this.uploadsList = uploadsResolved?.uploadList ?? [];
  }


  /**
   * Fetch the list of completed uploads from the server.
   * Used after a successful upload to refresh the list.
   * @returns An observable emitting the list of completed uploads
   */
  reloadImports() {
    const getFilesObservable = this.filesService.getAll();
    getFilesObservable.subscribe({
      next: data => {
        this.uploadsList = data;
      },
      error: err => {
        this.showErrorMessage("Failed to load uploads from server");
      }
    });

    return getFilesObservable;
  }


  /**
   * Called when user selects a file to upload
   * Handles the upload process and updates the UI accordingly
   * 
   * @param $event The selected files from the file input
   * @returns 
   */
  onFilesSelected($event: File[]) {
    const file = $event[0];

    if (!file) return;

    const pendingUploadImport = this.addPendingUpload(file.name);

    this.filesService.upload(file).subscribe({
      next: (event: HttpEvent<any>) => {
        switch (event.type) {
          // Request is complete, upload finished
          case HttpEventType.Response:
            // Remove the pending upload placeholder after the list is refreshed
            this.reloadImports().subscribe(() => this.removePendingUpload(pendingUploadImport));
            this.snackBar.openFromComponent(SnackbarMessageComponent, {
              duration: 3000,
              data: {
                icon: 'cloud_done',
                iconColor: '#4caf50',
                text: 'File uploaded successfully!'
              }
            });
            break;
          // Request sent, upload started
          case HttpEventType.Sent:
            this.snackBar.openFromComponent(SnackbarMessageComponent, {
              duration: 1500,
              data: {
                icon: 'cloud_upload',
                iconColor: '#d7e3ff',
                text: 'File uploaded started'
              }
            });
            break;
          // Upload progress update
          case HttpEventType.UploadProgress:
            if (event.total) {
              pendingUploadImport.uploadProgress = event.loaded / event.total;
            }
            break;
        }
      },
      error: (err) => {
        this.removePendingUpload(pendingUploadImport);
        this.showErrorMessage(`Upload failed. ${err?.error.error || ''}`);
      }
    });
  }

  /**
   * Add a new pending upload to the list to track upload in progress
   * 
   * @param fileName The name of the file being uploaded
   * @returns 
   */
  addPendingUpload(fileName: string) {
    const newUpload: PendingUpload = {
      uploadProgress: 0,
      source: fileName
    }

    this.pendingUploadsList.push(newUpload);

    return newUpload;
  }

  /**
   * Remove a pending upload from the list, after upload completes or fails
   * 
   * @param pendingUpload The pending upload to remove
   */
  removePendingUpload(pendingUpload: PendingUpload) {
    const index = this.pendingUploadsList.indexOf(pendingUpload);

    if (index !== -1) {
      this.pendingUploadsList.splice(index, 1);
    }
  }

  /**
   * Open the file dialog to select files for upload when user clicks the upload button
   */
  openUploader() {
    this.uploaderComponent.openFileDialog();
  }

  /**
   * Show an error message in a snackbar
   * @param message The error message to display
   */
  showErrorMessage(message: string) {
    this.snackBar.openFromComponent(SnackbarMessageComponent, {
      duration: 3000,
      data: {
        icon: 'error',
        iconColor: '#ba1a1a',
        text: message
      }
    });
  }

  // Returns true if there are any uploads (completed or pending)
  get listIsEmpty() {
    return this.uploadsList.length > 0 || this.pendingUploadsList.length > 0;
  }
}
