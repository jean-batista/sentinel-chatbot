import type { InputFieldProps } from '../../interfaces/ui';

export const InputField = ({
  id,
  label,
  icon: Icon,
  helperText,
  className = '',
  ...props
}: InputFieldProps) => {
  return (
    <div>
      <div className='mb-2 flex items-center justify-between'>
        <label
          htmlFor={id}
          className='block text-xs font-semibold uppercase tracking-wider text-neutral-400'
        >
          {label}
        </label>
        {helperText && (
          <span className='text-[11px] text-neutral-500'>{helperText}</span>
        )}
      </div>

      <div className='relative'>
        {Icon && (
          <Icon className='pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-neutral-500' />
        )}
        <input
          id={id}
          className={`w-full rounded-xl border border-neutral-800 bg-neutral-950/70 py-3 ${
            Icon ? 'pl-10' : 'pl-4'
          } pr-4 text-sm text-white placeholder-neutral-600 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500/50 ${className}`}
          {...props}
        />
      </div>
    </div>
  );
};