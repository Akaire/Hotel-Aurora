import { expect, test } from '@playwright/test';
import { HomePage, RoomSearch } from '../pages/HomePage';
import { ReservationConfirmationPage } from '../pages/ReservationConfirmationPage';
import { RoomResultsPage } from '../pages/RoomResultsPage';
import {
  addMinutes,
  attendeeCounts,
  boardQuantities,
  bookingDateOffsets,
  isolatedDateOffset,
  reservationContacts,
  roomSearch,
  rooms,
} from './test-data';

test('o calendário começa na primeira data permitida', async ({ page }) => {
  const home = new HomePage(page);
  await home.open();

  await expect.poll(() => home.selectedDate()).toBe(await home.earliestBookableDate());
});

test('recomenda salas adequadas e mantém todas as opções visíveis', async ({ page }) => {
  const home = await openHome(page);
  const results = await home.search(roomSearch(
    await home.dateFromEarliestBookableDate(bookingDateOffsets.nearTermSearch),
  ));

  expect(await results.recommendedRoomNames()).toContain(rooms.compact);
  expect(await results.recommendationsComeFirst()).toBe(true);
  expect(await results.roomNames()).toEqual(expect.arrayContaining(Object.values(rooms)));
});

test('indica incompatibilidade de capacidade e restrição da sala', async ({ page }) => {
  const home = await openHome(page);
  const results = await home.search(roomSearch(await home.dateFromEarliestBookableDate(bookingDateOffsets.nearTermSearch), {
    attendees: attendeeCounts.capacityBoundary,
    food: true,
  }));

  expect(await results.isUnavailable(rooms.compact)).toBe(true);
  expect(await results.unavailableReason(rooms.compact)).toContain('capacidade máxima');
  expect(await results.isUnavailable(rooms.restricted)).toBe(true);
  expect(await results.unavailableReason(rooms.restricted)).toContain('não permite comida');
});

test('considera a restrição de uso de óculos escuros por sala', async ({ page }) => {
  const home = await openHome(page);
  const results = await home.search(roomSearch(
    await home.dateFromEarliestBookableDate(bookingDateOffsets.nearTermSearch),
    { sunglasses: true },
  ));

  expect(await results.isUnavailable(rooms.restricted)).toBe(true);
  expect(await results.unavailableReason(rooms.restricted)).toContain('não permite o uso de óculos escuros');
  expect(await results.isUnavailable(rooms.compact)).toBe(false);
});

test('confirma uma reserva e apresenta os dados enviados', async ({ page }) => {
  const home = await openHome(page);
  const date = await home.dateFromEarliestBookableDate(isolatedDateOffset());
  const results = await home.search(roomSearch(date, { whiteboards: boardQuantities.one }));
  await results.reserveRoom(rooms.compact, reservationContacts.standard.company,
    reservationContacts.standard.representative, reservationContacts.standard.email);

  const confirmation = new ReservationConfirmationPage(page);
  await expect(page.getByRole('heading', { name: 'Reserva confirmada.' })).toBeVisible();
  expect(await confirmation.heading()).toContain('Reserva confirmada');
  expect(await confirmation.valueFor('Sala')).toBe(rooms.compact);
  expect(await confirmation.valueFor('Empresa')).toBe(reservationContacts.standard.company);
  expect(await confirmation.valueFor('Responsável')).toContain(reservationContacts.standard.representative);
  expect(await confirmation.valueFor('Responsável')).toContain(reservationContacts.standard.email);
});

test('bloqueia a sala durante a limpeza e libera após o intervalo configurado', async ({ page }) => {
  const home = await openHome(page);
  const date = await home.dateFromEarliestBookableDate(isolatedDateOffset());
  const { startsAt, endsAt } = await home.selectedSchedule();
  const nextSlot = await home.bookingSlotMinutes();
  const cleaning = await home.cleaningMinutes();
  const firstSearch = await home.search(roomSearch(date, { startsAt, endsAt }));
  await firstSearch.reserveRoom(rooms.compact, reservationContacts.cleaning.company,
    reservationContacts.cleaning.representative, reservationContacts.cleaning.email);
  await expect(page.getByRole('heading', { name: 'Reserva confirmada.' })).toBeVisible();

  const duringCleaning = await search(page, roomSearch(date, {
    startsAt: endsAt,
    endsAt: addMinutes(endsAt, nextSlot),
  }));
  expect(await duringCleaning.isUnavailable(rooms.compact)).toBe(true);
  expect(await duringCleaning.unavailableReason(rooms.compact)).toContain('período de limpeza');

  const afterCleaning = await search(page, roomSearch(date, {
    startsAt: addMinutes(endsAt, cleaning),
    endsAt: addMinutes(endsAt, cleaning + nextSlot),
  }));
  expect(await afterCleaning.isUnavailable(rooms.compact)).toBe(false);
});

test('considera o estoque compartilhado de quadros entre salas', async ({ page }) => {
  const home = await openHome(page);
  const date = await home.dateFromEarliestBookableDate(isolatedDateOffset());
  const requestedBoards = await home.maximumWhiteboards();
  test.skip(requestedBoards === 0, 'O ambiente não possui quadros cadastrados.');
  const firstSearch = await home.search(roomSearch(date, { whiteboards: requestedBoards }));
  await firstSearch.reserveRoom(rooms.medium, reservationContacts.equipment.company,
    reservationContacts.equipment.representative, reservationContacts.equipment.email);
  await expect(page.getByRole('heading', { name: 'Reserva confirmada.' })).toBeVisible();

  const secondSearch = await search(page, roomSearch(date, { whiteboards: boardQuantities.one }));
  expect(await secondSearch.isUnavailable(rooms.large)).toBe(true);
  expect(await secondSearch.unavailableReason(rooms.large)).toContain('quadros suficientes');
});

test('não envia a reserva com e-mail inválido', async ({ page }) => {
  const home = await openHome(page);
  const date = await home.dateFromEarliestBookableDate(bookingDateOffsets.isolatedMinimum);
  const results = await home.search(roomSearch(date));
  const form = results.reservationForm(rooms.compact);
  await form.fillDetails(reservationContacts.invalid.company, reservationContacts.invalid.representative,
    reservationContacts.invalid.email);

  expect(await form.isValid()).toBe(false);
  expect(await form.hasInvalidEmailFormat()).toBe(true);
  await form.submit();
  await expect(page).toHaveURL(/\/rooms$/);
});

test('aceita reunião no último horário disponível', async ({ page }) => {
  const home = await openHome(page);
  const latestSchedule = await home.latestSchedule();
  const results = await home.search(roomSearch(await home.dateFromEarliestBookableDate(isolatedDateOffset()), latestSchedule));
  await results.reserveRoom(rooms.compact, reservationContacts.latest.company,
    reservationContacts.latest.representative, reservationContacts.latest.email);

  await expect(page.getByRole('heading', { name: 'Reserva confirmada.' })).toBeVisible();
  const confirmation = new ReservationConfirmationPage(page);
  expect(await confirmation.valueFor('Sala')).toBe(rooms.compact);
  expect(await confirmation.valueFor('Quando')).toContain(latestSchedule.endsAt);
});

async function openHome(page: import('@playwright/test').Page): Promise<HomePage> {
  const home = new HomePage(page);
  await home.open();
  return home;
}

async function search(page: import('@playwright/test').Page, criteria: RoomSearch): Promise<RoomResultsPage> {
  const home = await openHome(page);
  return home.search(criteria);
}

