import type { FeatureItem } from '../../interfaces/landing';

export const FeatureCard = ({
  icon: Icon,
  title,
  description,
}: FeatureItem) => {
  return (
    <article className='feature-card rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8 transition-all duration-300'>
      <div className='mb-6 flex h-12 w-12 items-center justify-center rounded-xl border border-cyan-500/20 bg-cyan-500/10'>
        <Icon className='h-6 w-6 text-cyan-400' />
      </div>
      <h3 className='mb-3 text-xl font-bold'>{title}</h3>
      <p className='leading-relaxed text-neutral-400'>{description}</p>
    </article>
  );
};