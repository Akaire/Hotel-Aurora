import { Page } from '@playwright/test';
import { RoomResultsPage } from './RoomResultsPage';

export interface RoomSearch {
  date: string;
  attendees?: number;
  whiteboards?: number;
  food?: boolean;
  sunglasses?: boolean;
  startsAt?: string;
  endsAt?: string;
}

export class HomePage {
  constructor(private readonly page: Page) {}

  private get dateField() {
    return this.page.getByLabel('Data da reunião');
  }

  async open(): Promise<void> {
    await this.page.goto('/');
    await this.dateField.waitFor({ state: 'visible' });
  }

  async earliestBookableDate(): Promise<string | null> {
    return this.dateField.getAttribute('min');
  }

  async selectedDate(): Promise<string | null> {
    return this.dateField.inputValue();
  }

  async dateFromEarliestBookableDate(daysAfterEarliest = 0): Promise<string> {
    const earliestDate = await this.earliestBookableDate();
    if (!earliestDate) throw new Error('A data mínima de reserva não foi exibida.');
    const date = new Date(`${earliestDate}T00:00:00Z`);
    date.setUTCDate(date.getUTCDate() + daysAfterEarliest);
    return date.toISOString().slice(0, 10);
  }

  async selectedSchedule(): Promise<{ startsAt: string; endsAt: string }> {
    return {
      startsAt: await this.page.getByLabel('Começa às').inputValue(),
      endsAt: await this.page.getByLabel('Termina às').inputValue(),
    };
  }

  async latestSchedule(): Promise<{ startsAt: string; endsAt: string }> {
    const start = this.page.getByLabel('Começa às').locator('option');
    const end = this.page.getByLabel('Termina às').locator('option');
    const endsAt = (await end.last().getAttribute('value')) ?? '';
    const startOptions = await start.evaluateAll((options) => options.map((option) => (option as HTMLOptionElement).value));
    const startsAt = startOptions.filter((time) => time < endsAt).at(-1) ?? '';
    return {
      startsAt,
      endsAt,
    };
  }

  async bookingSlotMinutes(): Promise<number> {
    const startOptions = this.page.getByLabel('Começa às').locator('option');
    const first = await startOptions.nth(0).getAttribute('value');
    const second = await startOptions.nth(1).getAttribute('value');
    if (!first || !second) throw new Error('Não foi possível obter o intervalo de reserva.');
    const [firstHour, firstMinute] = first.split(':').map(Number);
    const [secondHour, secondMinute] = second.split(':').map(Number);
    return secondHour * 60 + secondMinute - firstHour * 60 - firstMinute;
  }

  async cleaningMinutes(): Promise<number> {
    const note = await this.page.locator('.booking-note').innerText();
    const minutes = note.match(/inclui (\d+) minutos/);
    if (!minutes) throw new Error('O intervalo de limpeza não foi informado.');
    return Number(minutes[1]);
  }

  async maximumWhiteboards(): Promise<number> {
    const options = this.page.getByLabel('Quadros').locator('option');
    const maximum = await options.last().getAttribute('value');
    if (maximum === null) throw new Error('O estoque de quadros não foi informado.');
    return Number(maximum);
  }

  async search(criteria: RoomSearch): Promise<RoomResultsPage> {
    await this.dateField.fill(criteria.date);
    if (criteria.startsAt) await this.page.getByLabel('Começa às').selectOption(criteria.startsAt);
    if (criteria.endsAt) await this.page.getByLabel('Termina às').selectOption(criteria.endsAt);
    if (criteria.attendees !== undefined) await this.page.getByLabel('Pessoas').fill(String(criteria.attendees));
    if (criteria.whiteboards !== undefined) await this.page.getByLabel('Quadros').selectOption(String(criteria.whiteboards));

    const foodOption = this.page.getByLabel('Vamos levar comida');
    if (criteria.food === true) {
      await foodOption.check();
    } else {
      await foodOption.uncheck();
    }

    const sunglassesOption = this.page.getByLabel('Vamos usar óculos escuros');
    if (criteria.sunglasses === true) {
      await sunglassesOption.check();
    } else {
      await sunglassesOption.uncheck();
    }

    await this.page.getByRole('button', { name: 'Procurar uma sala' }).click();
    return new RoomResultsPage(this.page);
  }
}
