import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FilesComponent } from './files.component';
import { DragDropUploadComponent } from '../common/drag-drop-upload/drag-drop-upload.component';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CommonModule } from '@angular/common';
import { of } from 'rxjs';
import { FilesService } from './files.service';
import { ActivatedRoute } from '@angular/router';

describe('FilesComponent', () => {
  let component: FilesComponent;
  let fixture: ComponentFixture<FilesComponent>;
  let mockFilesService: Partial<FilesService>;

  beforeEach(async () => {
    mockFilesService = {
      getAll: () => of([])
    };

    await TestBed.configureTestingModule({
      imports: [
        FilesComponent,
        CommonModule,
        MatToolbarModule,
        MatSnackBarModule,
        MatButtonModule,
        MatIconModule,
        DragDropUploadComponent
      ],
      providers: [
        { provide: FilesService, useValue: mockFilesService },
        { provide: ActivatedRoute, useValue: { snapshot: { data: { uploadsResolved: { uploadList: [] } } } } }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(FilesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should show drag and drop area when uploadsList is empty and show uploads list and upload button when not empty', () => {
    // Scenario 1: uploadsList empty
    component.uploadsList = [];
    component.pendingUploadsList = [];
    fixture.detectChanges();

    let dragDropArea = fixture.nativeElement.querySelector('.upload-drop-area');
    let uploadButton = fixture.nativeElement.querySelector('.upload-btn');
    let gridTiles = fixture.nativeElement.querySelectorAll('mat-grid-tile');

    expect(dragDropArea).withContext('Drag and drop area should be visible').toBeTruthy();
    expect(uploadButton).withContext('Upload button should be visible').toBeFalsy();
    expect(gridTiles.length).withContext('No grid tiles should be displayed').toBe(0);

    // Scenario 2: uploadsList has one upload
    component.uploadsList = [{
      source: 'test.csv', successCount: 1, errorCount: 0, importStartTime: new Date().toISOString(),
      id: 0
    }];
    fixture.detectChanges();

    dragDropArea = fixture.nativeElement.querySelector('.upload-drop-area');
    gridTiles = fixture.nativeElement.querySelectorAll('mat-grid-tile');
    uploadButton = fixture.nativeElement.querySelector('.upload-btn');

    expect(dragDropArea).withContext('Drag and drop area should be hidden').toBeDefined();
    expect(dragDropArea.hidden).withContext('Drag and drop area should be hidden').toBeTrue();
    expect(gridTiles.length).withContext('One grid tile should be displayed').toBe(1);
    expect(uploadButton).withContext('Upload button should be visible').toBeTruthy();
  });
});
