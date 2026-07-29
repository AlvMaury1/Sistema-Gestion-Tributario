export type Role = "ADMINISTRADOR" | "FISCALIZADOR" | "CONTRIBUYENTE";

export interface UserProfile {
  id: number;
  username: string;
  fullName: string;
  email?: string | null;
  role: Role;
  taxpayerId?: number | null;
  taxpayerNit?: string | null;
  taxpayerName?: string | null;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresAt: string;
  user: UserProfile;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface CatalogItem {
  id: number;
  code: string;
  name: string;
  special?: boolean | null;
  active?: boolean | null;
}

export interface Catalogs {
  taxpayerTypes: CatalogItem[];
  regimes: CatalogItem[];
  categories: CatalogItem[];
  economicActivities: CatalogItem[];
  taxes: CatalogItem[];
  roles: CatalogItem[];
}

export interface UserRecord {
  id: number;
  username: string;
  email?: string | null;
  fullName: string;
  role: Role;
  taxpayerId?: number | null;
  active: boolean;
  failedAttempts: number;
  lockedAt?: string | null;
  lastLogin?: string | null;
}

export interface TaxpayerSummary {
  id: number;
  nit: string;
  denomination: string;
  taxpayerType: string;
  regime: string;
  category: string;
  status: string;
}

export interface ObligationPeriod {
  id: number;
  year: number;
  period: number;
  dueDate: string;
  status: string;
  daysRemaining: number;
}

export interface Obligation {
  id: number;
  taxCode: string;
  taxName: string;
  form: string;
  periodicity: string;
  startDate: string;
  endDate?: string | null;
  periods: ObligationPeriod[];
}

export interface Product {
  id: number;
  code: string;
  description: string;
  unit: string;
  unitPrice: number;
  active: boolean;
}

export interface InvoiceLine {
  id?: number;
  productId: number;
  code?: string;
  description?: string;
  unit?: string;
  quantity: number;
  unitPrice: number;
  amount?: number;
}

export interface Invoice {
  id: number;
  number: number;
  emissionDate: string;
  issuerId: number;
  issuerNit: string;
  issuerName: string;
  receiverId?: number | null;
  receiverDocumentType: string;
  receiverDocumentNumber: string;
  receiverName: string;
  total: number;
  vat: number;
  appliedRate: number;
  status: string;
  cancellationReason?: string | null;
  lines: InvoiceLine[];
}

export interface TaxReturn {
  id: number;
  procedureNumber: string;
  taxCode: string;
  form: string;
  year: number;
  period: number;
  type: string;
  status: string;
  noMovement: boolean;
  declaredSales: number;
  declaredPurchases: number;
  debit: number;
  credit: number;
  netIncome: number;
  iueCompensation: number;
  taxDue: number;
  taxpayerCredit: number;
  appliedRate: number;
  late: boolean;
  filedAt: string;
  observations?: string | null;
  originalReturnId?: number | null;
}

export interface Payment {
  id: number;
  transactionNumber: string;
  collectingEntity: string;
  paymentDate: string;
  amount: number;
  appliedPrincipal: number;
  appliedInterest: number;
  appliedPenalty: number;
}

export interface Debt {
  slipId: number;
  calculationDate: string;
  originalPrincipal: number;
  outstandingPrincipal: number;
  updatedPrincipal: number;
  interest: number;
  penalty: number;
  total: number;
  overdueDays: number;
  status: string;
}

export interface PaymentSlip {
  id: number;
  orderNumber: string;
  returnId: number;
  procedureNumber: string;
  nit: string;
  taxpayerName: string;
  taxCode: string;
  year: number;
  period: number;
  originalAmount: number;
  dueDate: string;
  status: string;
  generatedAt: string;
  debt: Debt;
  payments: Payment[];
}

export interface AlertRecord {
  id: number;
  taxpayerId: number;
  nit: string;
  taxpayerName: string;
  taxCode: string;
  year: number;
  period: number;
  rule: string;
  difference: number;
  detail: string;
  status: string;
  detectedAt: string;
}

export interface VerificationOrder {
  id: number;
  number: string;
  taxpayerId: number;
  nit: string;
  taxpayerName: string;
  responsibleId: number;
  responsible: string;
  issuedAt: string;
  status: string;
  concludedAt?: string | null;
  hasFindings?: boolean | null;
  preliminaryDebt?: number | null;
  conclusion?: string | null;
  scopes: Array<{
    id: number;
    taxCode: string;
    year: number;
    periodFrom: number;
    periodTo: number;
  }>;
  findings: Array<{ id: number; description: string; amount: number }>;
}

export interface RevenueReport {
  fromPeriod: string;
  toPeriod: string;
  taxCode?: string | null;
  rows: Array<{
    year: number;
    period: number;
    taxCode: string;
    collected: number;
    previousPeriod: number;
    variation: number;
  }>;
  total: number;
}

export interface DelinquencyReport {
  calculatedAt: string;
  taxCode?: string | null;
  category?: string | null;
  rows: Array<{
    taxpayerId: number;
    nit: string;
    taxpayerName: string;
    category: string;
    taxCode: string;
    year: number;
    period: number;
    type: string;
    dueDate: string;
    debt: number;
  }>;
  totalDebt: number;
  affectedTaxpayers: number;
}

export interface TaxStatement {
  taxpayerId: number;
  nit: string;
  taxpayerName: string;
  year: number;
  rows: Array<{
    taxCode: string;
    year: number;
    period: number;
    returnStatus: string;
    taxDue: number;
    paid: number;
    outstanding: number;
  }>;
  totalTax: number;
  totalPaid: number;
  totalOutstanding: number;
}

export interface AuditLog {
  id: number;
  username: string;
  role: string;
  action: string;
  entity: string;
  entityId?: string | null;
  taxpayerId?: number | null;
  verificationOrderId?: number | null;
  before?: Record<string, unknown> | null;
  after?: Record<string, unknown> | null;
  sourceIp?: string | null;
  timestamp: string;
}
