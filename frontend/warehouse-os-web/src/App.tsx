import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AppShell } from './components/AppShell';
import { DashboardPage, LoginPage, ModulePlaceholderPage } from './pages/Pages';
import { InventoryPage } from './pages/InventoryPage';
import { ReceivingPage } from './pages/ReceivingPage';
import { OutboundPage } from './pages/OutboundPage';
import { StudioBuilderPage } from './pages/StudioBuilderPage';
import { WorkflowBuilderPage } from './pages/WorkflowBuilderPage';
import { BillingPage } from './pages/BillingPage';
import { AdminTenantsPage } from './pages/AdminTenantsPage';
import { AdminRolesPage } from './pages/AdminRolesPage';

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route element={<AppShell />}>
          <Route path="/wms/dashboard" element={<DashboardPage />} />
          <Route path="/wms/inventory" element={<InventoryPage />} />
          <Route path="/wms/receiving" element={<ReceivingPage />} />
          <Route path="/wms/outbound" element={<OutboundPage />} />
          <Route path="/wms/billing" element={<BillingPage />} />
          <Route path="/studio/apps" element={<StudioBuilderPage />} />
          <Route path="/studio/workflows" element={<WorkflowBuilderPage />} />
          <Route path="/admin/tenants" element={<AdminTenantsPage />} />
          <Route path="/admin/roles" element={<AdminRolesPage />} />
          <Route
            path="/portal"
            element={
              <ModulePlaceholderPage
                title="3PL Customer Portal"
                detail="Scoped strictly by owner_account_id."
              />
            }
          />
        </Route>
        <Route path="*" element={<Navigate to="/wms/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
