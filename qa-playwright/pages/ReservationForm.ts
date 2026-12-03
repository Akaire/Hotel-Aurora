import { Locator } from '@playwright/test';

export class ReservationForm {
  constructor(private readonly form: Locator) {}

  async fillDetails(company: string, representative: string, email: string): Promise<void> {
    await this.form.locator('input[name="companyName"]').fill(company);
    await this.form.locator('input[name="representativeName"]').fill(representative);
    await this.form.locator('input[name="representativeEmail"]').fill(email);
  }

  async isValid(): Promise<boolean> {
    return this.form.evaluate((element) => (element as HTMLFormElement).checkValidity());
  }

  async hasInvalidEmailFormat(): Promise<boolean> {
    return this.form.locator('input[name="representativeEmail"]')
      .evaluate((element) => (element as HTMLInputElement).validity.typeMismatch);
  }

  async submit(): Promise<void> {
    await this.form.getByRole('button', { name: 'Reservar esta sala' }).click();
  }
}
