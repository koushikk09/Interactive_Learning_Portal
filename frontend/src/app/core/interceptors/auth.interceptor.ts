import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const router = inject(Router);

  const clonedReq = req.clone({
    withCredentials: true
  });

  return next(clonedReq).pipe(

    catchError((err)=>{

      if(err.status === 401){
        router.navigate(['/login']); // auto logout
      }

      return throwError(()=>err);
    })

  );
};
export{};