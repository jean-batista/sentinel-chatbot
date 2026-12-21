import type { ButtonProps } from '../../interfaces/ui';
import type { ButtonVariant } from '../../types/ui';

const variantClasses: Record<ButtonVariant, string> = {
  primary:
    'bg-cyan-600 hover:bg-cyan-500 disabled:bg-cyan-800 text-white shadow-[0_0_20px_rgba(6,182,212,0.25)] hover:shadow-[0_0_25px_rgba(6,182,212,0.4)]',
  outline:
    'border border-cyan-500/40 text-cyan-400 hover:bg-cyan-500/10 disabled:opacity-50',
  danger:
    'bg-red-600 hover:bg-red-500 text-white disabled:opacity-50',
  ghost:
    'border border-neutral-700 text-neutral-300 hover:bg-white/5 disabled:opacity-50',
};

export const Button = ({
  variant = 'primary',
  isLoading = false,
  loadingText = 'Carregando...',
  fullWidth = false,
  disabled,
  className = '',
  children,
  ...props
}: ButtonProps) => {
  return (
    <button
      disabled={disabled || isLoading}
      className={`flex cursor-pointer items-center justify-center gap-2 rounded-xl px-6 py-3 text-sm font-bold transition-all disabled:cursor-not-allowed ${
        fullWidth ? 'w-full' : ''
      } ${variantClasses[variant]} ${className}`}
      {...props}
    >
      {isLoading ? (
        <>
          <span className='h-4 w-4 animate-spin rounded-full border-2 border-white/30 border-t-white' />
          {loadingText}
        </>
      ) : (
        children
      )}
    </button>
  );
};