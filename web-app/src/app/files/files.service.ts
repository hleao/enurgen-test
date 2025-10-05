import { Injectable, ViewChild } from '@angular/core';
import { HttpClient, HttpEvent, HttpEventType } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Upload } from './file';

/**
 * Service to interact with the backend API for file uploads
 * Provides methods to get the list of uploads and to upload new files
 */
@Injectable({
    providedIn: 'root'
})
export class FilesService {

    private baseUrl = 'http://localhost:8080/uploads';

    constructor(private http: HttpClient) { }

    /**
     *  Fetches the list of completed uploads from the server
     * @returns An observable emitting the list of completed uploads
     */
    getAll(): Observable<Upload[]> {
        return this.http.get<any>(this.baseUrl).pipe(
            map(response => response._embedded?.uploads ?? [])
        );
    }

    /**
     * Uploads a single file to the server
     * 
     * @param file 
     * @returns  An observable emitting the HTTP events during the upload process
     */
    upload(file: File): Observable<HttpEvent<any>> {
        const formData = new FormData();
        formData.append('file', file, file.name);

        console.log(`Sending file ${file.name}`);

        return this.http.post(this.baseUrl, formData, {
            reportProgress: true,
            observe: 'events'
        });
    }
}
