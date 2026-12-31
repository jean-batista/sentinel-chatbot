import { ChevronLeft, ChevronRight } from 'lucide-react';

interface AdminUsersPaginationProps {
  page: number;
  totalPages: number;
  onPageChange: (nextPage: number) => void;
}

export const AdminUsersPagination = ({
  page,
  totalPages,
  onPageChange,
}: AdminUsersPaginationProps) => (
  <div className='mt-6 flex items-center justify-between gap-4 rounded-2xl border border-white/5 bg-neutral-900/70 px-4 py-3 text-xs text-neutral-400'>
    <span>
      Página <strong className='text-white'>{page + 1}</strong> de{' '}
      <strong className='text-white'>{totalPages}</strong>
    </span>
    <div className='flex items-center gap-2'>
      <button
        type='button'
        disabled={page <= 0}
        onClick={() => onPageChange(page - 1)}
        className='flex cursor-pointer items-center gap-1 rounded-lg border border-neutral-800 px-3 py-1.5 font-medium text-neutral-300 transition hover:border-cyan-500/40 hover:text-white disabled:cursor-not-allowed disabled:opacity-40'
      >
        <ChevronLeft className='h-4 w-4' />
        Anterior
      </button>
      <button
        type='button'
        disabled={page + 1 >= totalPages}
        onClick={() => onPageChange(page + 1)}
        className='flex cursor-pointer items-center gap-1 rounded-lg border border-neutral-800 px-3 py-1.5 font-medium text-neutral-300 transition hover:border-cyan-500/40 hover:text-white disabled:cursor-not-allowed disabled:opacity-40'
      >
        Próxima
        <ChevronRight className='h-4 w-4' />
      </button>
    </div>
  </div>
);
