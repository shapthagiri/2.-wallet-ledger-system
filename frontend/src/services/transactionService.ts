
import axiosInstance from '../api/axiosInstance'

// ==================== DEPOSIT ====================

export type DepositRequest = {
    amount: number
    description?: string
}

export type DepositResponse = {
    transactionId: string
    type: string
    amount: number
    status: string
    description: string | null
    createdAt: string
    walletBalance: number
}

export const depositMoney = async (
    request: DepositRequest
): Promise<DepositResponse> => {

    const idempotencyKey = crypto.randomUUID()

    const response = await axiosInstance.post<DepositResponse>(
        '/api/v1/transactions/deposit',
        request,
        {
            headers: {
                'Idempotency-Key': idempotencyKey,
            },
        }
    )

    return response.data
}

// ==================== WITHDRAWAL ====================

export type WithdrawRequest = DepositRequest
export type WithdrawalResponse = DepositResponse

export const withdrawMoney = async (
    request: WithdrawRequest
): Promise<WithdrawalResponse> => {

    const idempotencyKey = crypto.randomUUID()

    const response = await axiosInstance.post<WithdrawalResponse>(
        '/api/v1/transactions/withdraw',
        request,
        {
            headers: {
                'Idempotency-Key': idempotencyKey,
            },
        }
    )

    return response.data
}

// ==================== TRANSFER ====================

export type TransferRequest = {
    recipientEmail: string
    amount: number
    description?: string
}

export type TransferResponse = {
    transactionId: string
    transferReference: string
    type: string
    recipientEmail: string
    amount: number
    status: string
    description: string | null
    createdAt: string
    remainingBalance: number
}

export const transferMoney = async (
    request: TransferRequest
): Promise<TransferResponse> => {

    const idempotencyKey = crypto.randomUUID()

    const response = await axiosInstance.post<TransferResponse>(
        '/api/v1/transactions/transfer',
        request,
        {
            headers: {
                'Idempotency-Key': idempotencyKey,
            },
        }
    )

    return response.data
}

// ==================== TRANSACTION HISTORY ====================

export type TransactionHistoryItem = {
    transactionId: string
    type: string
    amount: number
    status: string
    description: string | null
    createdAt: string
}

export type TransactionHistoryResponse = {
    content: TransactionHistoryItem[]
    page: number
    size: number
    totalElements: number
    totalPages: number
    last: boolean
}

export const getMyTransactions = async (
    page = 0,
    size = 10
): Promise<TransactionHistoryResponse> => {

    const response = await axiosInstance.get<TransactionHistoryResponse>(
        '/api/v1/transactions',
        {
            params: { page, size },
        }
    )

    return response.data
}
