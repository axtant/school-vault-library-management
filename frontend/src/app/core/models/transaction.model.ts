export type TransactionStatus = 'ISSUED' | 'RETURNED' | 'OVERDUE';

export interface Transaction {
  id: number;
  bookId: number;
  bookTitle: string;
  memberId: number;
  memberName: string;
  issuedAt: string;
  dueDate: string;
  returnedAt?: string | null;
  status: TransactionStatus;
}

export interface IssueBookRequest {
  bookId: number;
  memberId: number;
  dueDate: string;
}
