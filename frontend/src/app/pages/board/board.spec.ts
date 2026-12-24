import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { Board } from './board';

describe('Board', () => {
  let page: Board;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Board],
      providers: [
        provideHttpClient(), provideHttpClientTesting(), provideRouter([]),
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ id: '7' }) } } }
      ]
    });
    page = TestBed.createComponent(Board).componentInstance;
    http = TestBed.inject(HttpTestingController);
  });

  it('range les tâches dans la bonne colonne', () => {
    http.expectOne('/api/projects/7/tasks').flush([
      { id: 1, title: 'A', status: 'TODO' },
      { id: 2, title: 'B', status: 'DONE' }
    ]);
    expect(page.tasksOf('TODO').map(t => t.title)).toEqual(['A']);
    expect(page.tasksOf('DONE').map(t => t.title)).toEqual(['B']);
  });

  it("n'ajoute pas les idées de l'IA sans validation", () => {
    page.goal = 'préparer un exposé';
    page.askAi();
    http.expectOne('/api/ai/suggestions').flush(['Choisir le sujet', 'Écrire le plan']);
    expect(page.suggestions().length).toBe(2);
    expect(page.tasks().length).toBe(0);
  });
});
