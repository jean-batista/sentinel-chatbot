import { useState } from 'react';
import { Eye, EyeOff, Lock } from 'lucide-react';
import type { PasswordFieldProps } from '../../interfaces/ui';

export const PasswordField = ({
  id,
  label,
  icon: Icon = Lock,
  showToggle = true,
  className = '',
  ...props
}: PasswordFieldProps) => {
  const [visible, setVisible] = useState(false);

  return (
    <div>
      <label
        htmlFor={id}
        className='mb-2 block text-xs font-semibold uppercase tracking-wider text-neutral-400'
      >
        {label}
      </label>

      <div className='relative'>
        {Icon && (
          <Icon className='pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-neutral-500' />
        )}
        <input
          id={id}
          type={visible ? 'text' : 'password'}
          className={`w-full rounded-xl border border-neutral-800 bg-neutral-950/70 py-3 ${
            Icon ? 'pl-10' : 'pl-4'
          } ${
            showToggle ? 'pr-10' : 'pr-4'
          } text-sm text-white placeholder-neutral-600 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500/50 ${className}`}
          {...props}
        />

        {showToggle && (
          <button
            type='button'
            onClick={() => setVisible((prev) => !prev)}
            className='absolute right-3 top-1/2 -translate-y-1/2 cursor-pointer text-neutral-500 transition hover:text-cyan-400'
            aria-label={`Mostrar ou ocultar ${label.toLowerCase()}`}
          >
            {visible ? (
              <EyeOff className='h-4 w-4' />
            ) : (
              <Eye className='h-4 w-4' />
            )}
          </button>
        )}
      </div>
    </div>
  );
};