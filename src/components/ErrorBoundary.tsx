import { Component, type ErrorInfo, type ReactNode } from 'react';
import { AlertCircle, RotateCcw } from 'lucide-react';

interface ErrorBoundaryProps {
  children: ReactNode;
}

interface ErrorBoundaryState {
  hasError: boolean;
}

export class ErrorBoundary extends Component<
  ErrorBoundaryProps,
  ErrorBoundaryState
> {
  public state: ErrorBoundaryState = { hasError: false };

  public static getDerivedStateFromError(): ErrorBoundaryState {
    return { hasError: true };
  }

  public componentDidCatch(error: Error, info: ErrorInfo): void {
    console.error('ReelCraft UI Error:', error, info.componentStack);
  }

  private handleRetry = (): void => {
    this.setState({ hasError: false });
  };

  public render(): ReactNode {
    if (this.state.hasError) {
      return (
        <div className="min-h-[100dvh] bg-[#F7F7F5] flex items-center justify-center p-5">
          <div className="w-full max-w-[360px] bg-white border border-[#E5E5E0] rounded-[12px] p-6 text-center shadow-sm">
            <div className="mx-auto mb-3 w-12 h-12 rounded-full bg-[#FEF2F2] text-[#E14D2A] flex items-center justify-center">
              <AlertCircle className="w-6 h-6" aria-hidden="true" />
            </div>
            <h1 className="text-lg font-semibold text-[#141413] leading-snug">
              Something went wrong
            </h1>
            <p className="mt-2 text-sm text-[#5F5F5A] leading-relaxed">
              This screen could not load. Please retry to continue working on
              your Reel.
            </p>
            <button
              type="button"
              onClick={this.handleRetry}
              className="mt-5 w-full min-h-[48px] px-4 rounded-[10px] bg-[#E14D2A] text-white text-sm font-semibold leading-snug inline-flex items-center justify-center gap-2 hover:opacity-95 active:opacity-90"
            >
              <RotateCcw className="w-4 h-4 shrink-0" aria-hidden="true" />
              <span>Try again</span>
            </button>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}
