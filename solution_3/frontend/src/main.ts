import { registerLocaleData } from '@angular/common';
import localeEnAu from '@angular/common/locales/en-AU';
import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

registerLocaleData(localeEnAu);

bootstrapApplication(App, appConfig).catch((err) => console.error(err));
