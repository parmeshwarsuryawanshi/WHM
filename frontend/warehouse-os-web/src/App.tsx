import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AppShell } from './components/AppShell';
import { DashboardPage, LoginPage } from './pages/Pages';
import { InventoryPage } from './pages/InventoryPage';
import { ReceivingPage } from './pages/ReceivingPage';
import { OutboundPage } from './pages/OutboundPage';
import { StudioBuilderPage } from './pages/StudioBuilderPage';
import { WorkflowBuilderPage } from './pages/WorkflowBuilderPage';
import { BillingPage } from './pages/BillingPage';
import { ToolsPage } from './pages/ToolsPage';
import { TallySyncPage } from './pages/TallySyncPage';
import { CustomRecordsPage } from './pages/CustomRecordsPage';
import { AdminTenantsPage } from './pages/AdminTenantsPage';
import { AdminRolesPage } from './pages/AdminRolesPage';
import { CustomerPortalPage } from './pages/CustomerPortalPage';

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
          <Route path="/wms/tools" element={<ToolsPage />} />
          <Route path="/wms/tally" element={<TallySyncPage />} />
          <Route path="/studio/apps" element={<StudioBuilderPage />} />
          <Route path="/studio/workflows" element={<WorkflowBuilderPage />} />
          <Route path="/studio/records" element={<CustomRecordsPage />} />
          <Route path="/admin/tenants" element={<AdminTenantsPage />} />
          <Route path="/admin/roles" element={<AdminRolesPage />} />
          <Route path="/portal" element={<CustomerPortalPage />} />
        </Route>
        <Route path="*" element={<Navigate to="/wms/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
