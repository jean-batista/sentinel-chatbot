import type { SectionHeaderProps } from '../../interfaces/landing';

export const SectionHeader = ({
  badge,
  title,
  highlight,
  description,
  badgeIcon: BadgeIcon,
}: SectionHeaderProps) => {
  return (
    <div className='mx-auto flex max-w-4xl flex-col items-center gap-6 text-center'>
      {BadgeIcon ? (
        <div className='inline-flex items-center gap-2 rounded-full border border-cyan-500/20 bg-cyan-500/10 px-3 py-1 text-xs font-bold uppercase tracking-widest text-cyan-400'>
          <BadgeIcon className='h-4 w-4' />
          {badge}
        </div>
      ) : (
        <span className='font-bold uppercase tracking-widest text-cyan-500'>
          {badge}
        </span>
      )}

      <h2 className='text-4xl font-extrabold leading-tight md:text-6xl'>
        {title}{' '}
        {highlight && (
          <>
            <br />
            <span className='text-cyan-500'>{highlight}</span>
          </>
        )}
      </h2>

      <p className='max-w-2xl text-lg leading-relaxed text-neutral-400'>
        {description}
      </p>
    </div>
  );
};