import { TestBed } from '@angular/core/testing';
import { CanActivateFn } from '@angular/router';

import { noDocenteGuard } from './no-docente-guard';

describe('noDocenteGuard', () => {
  const executeGuard: CanActivateFn = (...guardParameters) =>
    TestBed.runInInjectionContext(() => noDocenteGuard(...guardParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeGuard).toBeTruthy();
  });
});
