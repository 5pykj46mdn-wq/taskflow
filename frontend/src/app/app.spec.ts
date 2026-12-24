import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  function start(token: string | null): HTMLElement {
    localStorage.clear();
    if (token) localStorage.setItem('taskflow_token', token);
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    return fixture.nativeElement;
  }

  afterEach(() => localStorage.clear());

  it('cache la barre du haut si on est déconnecté', () => {
    expect(start(null).querySelector('app-topbar')).toBeNull();
  });

  it('montre la barre du haut si on est connecté', () => {
    expect(start('badge').querySelector('app-topbar')).not.toBeNull();
  });
});
