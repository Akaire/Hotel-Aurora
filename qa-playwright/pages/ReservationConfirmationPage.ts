import { Locator, Page } from '@playwright/test';

export class ReservationConfirmationPage {
  constructor(private readonly page: Page) {}

  async heading(): Promise<string> {
    return this.page.getByRole('heading', { name: 'Reserva confirmada.' }).innerText();
  }

  private receiptRow(label: string): Locator {
    return this.page.locator('.receipt > div').filter({
      has: this.page.locator('dt', { hasText: new RegExp(`^${label}$`) }),
    });
  }

  async valueFor(label: string): Promise<string> {
    return this.receiptRow(label).locator('dd').innerText();
  }
}
