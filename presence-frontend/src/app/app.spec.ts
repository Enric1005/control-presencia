import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { App } from './app';
import { MockSessionService, mockCredentials } from './core/adapters/mock-session-service';
import { sessionService } from './core/ports/session-service';
import { CurrentSession } from './core/session/current-session';
import { routes } from './app.routes';

describe('App', () => {
  let fixture: ComponentFixture<App>;
  let router: Router;

  beforeEach(async () => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: sessionService, useClass: MockSessionService },
      ],
    });
    fixture = TestBed.createComponent(App);
    router = TestBed.inject(Router);
    await router.navigateByUrl('/');
    await fixture.whenStable();
  });

  function page(): HTMLElement {
    return fixture.nativeElement;
  }

  function write(field: string, value: string): void {
    const input = page().querySelector<HTMLInputElement>(`#${field}`)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  async function signInWith(password: string): Promise<void> {
    write('email', mockCredentials.email);
    write('password', password);
    page().querySelector<HTMLButtonElement>('form button')!.click();
    await fixture.whenStable();
  }

  it('asks to sign in before anything else', () => {
    expect(router.url).toBe('/sign-in');
    expect(page().querySelector('header')).toBeNull();
  });

  it('signs in, opens each module and signs out', async () => {
    await signInWith(mockCredentials.password);
    await vi.waitUntil(() => router.url === '/punching');
    await router.navigateByUrl('/scheduling');
    expect(router.url).toBe('/scheduling/centers');
    expect(page().querySelector('nav a[aria-current="page"]')?.textContent?.trim()).toBe('Centros');

    page().querySelector<HTMLButtonElement>('header button')!.click();
    await vi.waitUntil(() => router.url === '/sign-in');

    expect(TestBed.inject(CurrentSession).session()).toBeNull();
  });

  it('says why the sign in failed and stays there', async () => {
    await signInWith('otra');

    expect(page().querySelector('[role="alert"]')?.textContent).toBe(
      'El correo o la contraseña no son correctos',
    );
    expect(router.url).toBe('/sign-in');
  });
});
