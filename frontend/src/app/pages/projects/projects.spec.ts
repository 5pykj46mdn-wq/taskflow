import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { Projects } from './projects';

describe('Projects', () => {
  let page: Projects;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Projects],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    page = TestBed.createComponent(Projects).componentInstance;
    http = TestBed.inject(HttpTestingController);
  });

  const project = (totalTasks: number, doneTasks: number) =>
    ({ id: 1, name: 'Test', description: null, createdAt: '', totalTasks, doneTasks });

  it("calcule le pourcentage d'avancement", () => {
    expect(page.percent(project(5, 3))).toBe(60);
    expect(page.percent(project(0, 0))).toBe(0);
  });

  it('ne crée pas de projet sans nom', () => {
    page.newName = '   ';
    page.create('EMPTY');
    http.expectNone(request => request.method === 'POST');
    expect(page.error()).not.toBe('');
  });

  it('envoie le nom et le modèle choisi', () => {
    page.newName = 'Mon examen';
    page.create('EXAM');
    const call = http.expectOne(request => request.method === 'POST');
    expect(call.request.body).toEqual({ name: 'Mon examen', template: 'EXAM' });
  });
});
