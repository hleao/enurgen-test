import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent, HttpEventType } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { MeasurementImport } from './file';

@Injectable({
    providedIn: 'root'
})
export class MeasurementImportService {
    private baseUrl = 'http://localhost:8080/imports';

    constructor(private http: HttpClient) { }

    // 🔹 Fetch list (Spring Data REST wraps in _embedded)
    getAll(): Observable<MeasurementImport[]> {
        return this.http.get<any>(this.baseUrl).pipe(
            map(response => response._embedded?.imports ?? [])
        );
    }

    // 🔹 Fetch single by id
    getOne(id: number): Observable<MeasurementImport> {
        return this.http.get<MeasurementImport>(`${this.baseUrl}/${id}`);
    }

    upload(file: File) {
        const formData = new FormData();
        formData.append('file', file, file.name);

        console.log(`Sending file ${file.name}`);


        //   this.uploading = true;

        this.http.post('http://localhost:8080/measurements/import', formData, {
            reportProgress: true,
            observe: 'events'
        }).pipe(
            // finalize(() => this.uploading = false)
        ).subscribe({
            next: (event: HttpEvent<any>) => {
                if (event.type === HttpEventType.Response) {
                    console.log('Upload complete:', event.body);
                    // this.uploading = false;
                    // this.uploadComplete.emit();
                }
            },
            error: (err) => console.error('Upload failed:', err)
        });
    }
}
