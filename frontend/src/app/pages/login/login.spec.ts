import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Login } from './login';

describe('Login', () => {
  let page: Login;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    const fixture = TestBed.createComponent(Login);
    page = fixture.componentInstance;
    fixture.detectChanges();
    http = TestBed.inject(HttpTestingController);
  });

  function fillRegisterForm(confirmPassword: string): void {
    page.toggleMode();
    page.form.setValue({
      email: 'lina@test.com',
      password: 'motdepasse',
      profile: {
        firstName: 'Lina', lastName: 'Test', confirmPassword,
        job: 'STUDENT', mainUse: 'STUDIES'
      }
    });
  }

  it('connexion : envoie seulement e-mail et mot de passe', () => {
    page.form.patchValue({ email: 'lina@test.com', password: 'motdepasse' });
    page.submit();
    const call = http.expectOne('/api/auth/login');
    expect(call.request.body).toEqual({ email: 'lina@test.com', password: 'motdepasse' });
  });

  it('inscription : envoie toutes les informations', () => {
    fillRegisterForm('motdepasse');
    page.submit();
    const call = http.expectOne('/api/auth/register');
    expect(call.request.body).toEqual({
      email: 'lina@test.com', password: 'motdepasse', confirmPassword: 'motdepasse',
      firstName: 'Lina', lastName: 'Test', job: 'STUDENT', mainUse: 'STUDIES'
    });
  });

  it("inscription : n'envoie rien si les mots de passe sont différents", () => {
    fillRegisterForm('autrechose');
    page.submit();
    http.expectNone('/api/auth/register');
    expect(page.error()).toContain('pas identiques');
  });
});