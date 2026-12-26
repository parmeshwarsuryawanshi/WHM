import { expect, test } from '@playwright/test';

test.describe('WarehouseOS Web Workspace Smoke Tests', () => {
  test('navigates core WMS views and GST billing calculator', async ({ page }) => {
    await page.goto('/wms/dashboard');
    await expect(page.getByText('WarehouseOS')).toBeVisible();

    await page.getByRole('link', { name: 'Inventory Balances' }).click();
    await expect(page.getByRole('heading', { name: 'Inventory Balances' })).toBeVisible();
    await expect(page.getByText('SKU-AUTO-101')).toBeVisible();

    await page.getByRole('link', { name: 'Inbound Receiving' }).click();
    await expect(page.getByRole('heading', { name: 'Inbound Receiving (GRN)' })).toBeVisible();
    await page.getByRole('button', { name: 'Post Goods Receipt' }).click();
    await expect(page.getByText('GRN-2026-0001')).toBeVisible();

    await page.getByRole('link', { name: 'Outbound Fulfillment' }).click();
    await expect(page.getByRole('heading', { name: /Outbound Fulfillment/ })).toBeVisible();
    await page.getByRole('button', { name: 'Confirm Pick' }).click();
    await page.getByRole('button', { name: 'Pack Carton' }).click();
    await expect(page.getByText(/LBL-CTN-001/)).toBeVisible();

    await page.getByRole('link', { name: 'GST Billing & Challan' }).click();
    await expect(page.getByRole('heading', { name: /GST Billing/ })).toBeVisible();
    await page.getByRole('button', { name: 'Calculate GST Quote' }).click();
    await expect(page.getByText('₹11800.00')).toBeVisible();
  });

  test('switches into Low-Code Studio and Workflow Builder', async ({ page }) => {
    await page.goto('/studio/apps');
    await expect(page.getByRole('button', { name: 'Studio' })).toBeVisible();
    await page.getByRole('button', { name: 'Studio' }).click();
    await expect(page.getByRole('link', { name: 'Workflows & Rules' })).toBeVisible();
    await page.getByRole('link', { name: 'Workflows & Rules' }).click();
    await expect(page).toHaveURL(/\/studio\/workflows/);
  });
});
