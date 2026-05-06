import React from 'react';

const SkeletonBlock = ({ className = '' }) => (
  <div className={`skeleton-shimmer rounded-2xl ${className}`} />
);

const LoadingSkeleton = ({ type = 'grid', count = 4 }) => {
  if (type === 'hero') {
    return (
      <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        <div className="overflow-hidden rounded-[2rem] border border-white/70 bg-white/80 p-6 shadow-soft backdrop-blur sm:p-10">
          <SkeletonBlock className="mb-4 h-4 w-32 rounded-full" />
          <SkeletonBlock className="mb-4 h-16 w-full max-w-2xl" />
          <SkeletonBlock className="mb-8 h-5 w-full max-w-xl" />
          <div className="flex flex-col gap-3 sm:flex-row">
            <SkeletonBlock className="h-14 flex-1 rounded-full" />
            <SkeletonBlock className="h-14 w-full rounded-full sm:w-40" />
          </div>
        </div>
      </div>
    );
  }

  if (type === 'detail') {
    return (
      <div className="mx-auto grid max-w-7xl gap-8 px-4 py-10 sm:px-6 lg:grid-cols-[0.9fr_1.1fr] lg:px-8">
        <SkeletonBlock className="h-[480px] rounded-[2rem]" />
        <div className="space-y-4 rounded-[2rem] border border-white/70 bg-white/80 p-6 shadow-soft backdrop-blur">
          <SkeletonBlock className="h-6 w-24 rounded-full" />
          <SkeletonBlock className="h-12 w-full max-w-xl" />
          <SkeletonBlock className="h-5 w-56" />
          <SkeletonBlock className="h-32 w-full" />
          <SkeletonBlock className="h-14 w-full rounded-2xl" />
          <SkeletonBlock className="h-14 w-full rounded-2xl" />
        </div>
      </div>
    );
  }

  if (type === 'list') {
    return (
      <div className="space-y-4">
        {Array.from({ length: count }).map((_, index) => (
          <div key={index} className="rounded-[1.5rem] border border-white/70 bg-white/85 p-4 shadow-card">
            <div className="flex gap-4">
              <SkeletonBlock className="h-24 w-16 shrink-0 rounded-2xl" />
              <div className="flex-1 space-y-3">
                <SkeletonBlock className="h-5 w-2/3" />
                <SkeletonBlock className="h-4 w-1/3" />
                <SkeletonBlock className="h-10 w-40 rounded-full" />
              </div>
            </div>
          </div>
        ))}
      </div>
    );
  }

  return (
    <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-4">
      {Array.from({ length: count }).map((_, index) => (
        <div key={index} className="overflow-hidden rounded-[1.75rem] border border-white/70 bg-white/85 shadow-card">
          <SkeletonBlock className="h-64 w-full rounded-none" />
          <div className="space-y-4 p-5">
            <SkeletonBlock className="h-4 w-20 rounded-full" />
            <SkeletonBlock className="h-6 w-full" />
            <SkeletonBlock className="h-4 w-2/3" />
            <div className="flex items-center justify-between">
              <SkeletonBlock className="h-7 w-24" />
              <SkeletonBlock className="h-10 w-24 rounded-full" />
            </div>
          </div>
        </div>
      ))}
    </div>
  );
};

export default LoadingSkeleton;
