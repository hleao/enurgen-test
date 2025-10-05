import { CommonModule } from "@angular/common";
import { Component, Inject } from "@angular/core";
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { MAT_SNACK_BAR_DATA, MatSnackBarRef } from "@angular/material/snack-bar";

export interface SnackbarMessageData {
    text: string;
    icon: string;
    iconColor: string;
}

/**
 * Custom Snackbar so we can add a custom colored icon to the message.
 */
@Component({
    standalone: true,
    imports: [CommonModule, MatIconModule, MatButtonModule],
  template: `
    <div class="snackbar-container">
      <div class="snackbar-content">
        <mat-icon *ngIf="data.icon" [style.color]="data.iconColor"  >{{ data.icon }}</mat-icon>
        <span>{{ data.text }}</span>
      </div>
      <button mat-button color="accent" (click)="snackBarRef.dismiss()">Close</button>
    </div>
  `,
  styles: [`
    .snackbar-container {
      display: flex;
      align-items: center;
      justify-content: space-between;
      width: 100%;
      gap: 40px;
    }

    .snackbar-content {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    mat-icon {
      font-size: 20px;
    }
  `]
})
export class SnackbarMessageComponent {
    constructor(
        public snackBarRef: MatSnackBarRef<SnackbarMessageComponent>,
        @Inject(MAT_SNACK_BAR_DATA) public data: any
    ) { }
}