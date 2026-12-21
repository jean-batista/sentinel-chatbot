import { AlertCircle, CheckCircle2 } from 'lucide-react';
import type { FeedbackAlertProps } from '../../interfaces/ui';

export const FeedbackAlert = ({ type, message }: FeedbackAlertProps) => {
  const isSuccess = type === 'success';

  return (
    <div
      className={`flex items-center gap-3 rounded-xl border p-4 text-sm ${
        isSuccess
          ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-400'
          : 'border-red-500/30 bg-red-500/10 text-red-400'
      }`}
    >
      {isSuccess ? (
        <CheckCircle2 className='h-5 w-5 shrink-0' />
      ) : (
        <AlertCircle className='h-5 w-5 shrink-0' />
      )}
      <span>{message}</span>
    </div>
  );
};