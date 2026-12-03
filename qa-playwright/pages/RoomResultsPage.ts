import { Locator, Page } from '@playwright/test';
import { ReservationForm } from './ReservationForm';

export class RoomResultsPage {
  constructor(private readonly page: Page) {}

  private get cards(): Locator {
    return this.page.locator('article.room-card');
  }

  private roomCard(roomName: string): Locator {
    return this.cards.filter({ has: this.page.getByRole('heading', { name: roomName, exact: true }) });
  }

  async roomNames(): Promise<string[]> {
    return (await this.cards.locator('h2').allTextContents()).map((name) => name.trim());
  }

  async recommendedRoomNames(): Promise<string[]> {
    const names: string[] = [];
    for (const card of await this.cards.all()) {
      if (await card.locator('.badge').count() > 0) {
        names.push((await card.locator('h2').innerText()).trim());
      }
    }
    return names;
  }

  async recommendationsComeFirst(): Promise<boolean> {
    let foundUnrecommended = false;
    let foundRecommendation = false;

    for (const card of await this.cards.all()) {
      const recommended = await card.locator('.badge').count() > 0;
      if (recommended && foundUnrecommended) return false;
      if (recommended) foundRecommendation = true;
      else foundUnrecommended = true;
    }

    return foundRecommendation;
  }

  async isUnavailable(roomName: string): Promise<boolean> {
    return (await this.roomCard(roomName).getAttribute('class'))?.includes('unavailable') ?? false;
  }

  async unavailableReason(roomName: string): Promise<string> {
    return this.roomCard(roomName).locator('.unavailable-reason').innerText();
  }

  reservationForm(roomName: string): ReservationForm {
    return new ReservationForm(this.roomCard(roomName).locator('form.reserve-form'));
  }

  async reserveRoom(roomName: string, company: string, representative: string, email: string): Promise<void> {
    const form = this.reservationForm(roomName);
    await form.fillDetails(company, representative, email);
    await form.submit();
  }
}
