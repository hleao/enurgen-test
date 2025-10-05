import { inject } from '@angular/core';
import { Observable, catchError, of, map } from 'rxjs';
import { Upload } from './file';
import { FilesService } from './files.service';

export interface UploadsResolved {
    uploadList?: Upload[];
    error?: string;
}

/**
 *  Resolver function to fetch the list of completed uploads before activating the route
 *  
 * @returns 
 */
export const uploadsResolver = (): Observable<UploadsResolved> => {
    const importService = inject(FilesService);

    return importService.getAll().pipe(
        map(uploadList => ({ uploadList })), // wrap success response
        catchError((error) => {
            const errorMsg = error?.message || 'Unknown error';

            return of({ error: errorMsg });
        })
    );
};
