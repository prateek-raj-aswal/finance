import type { Metadata } from 'next';
import { Inter_Tight, Fraunces } from 'next/font/google';
import './globals.css';
import { QueryProvider } from '@/providers/QueryProvider';

const interTight = Inter_Tight({
  subsets: ['latin'],
  weight: ['400', '500', '600'],
  variable: '--font-inter-tight',
});

const fraunces = Fraunces({
  subsets: ['latin'],
  weight: ['300', '400', '500'],
  axes: ['opsz'],
  variable: '--font-fraunces',
});

export const metadata: Metadata = {
  title: 'APOS Finance',
  description: 'AI-Assisted Personal Finance Operating System',
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en" className={`${interTight.variable} ${fraunces.variable}`}>
      <body className="bg-background text-text-primary">
        <QueryProvider>{children}</QueryProvider>
      </body>
    </html>
  );
}
