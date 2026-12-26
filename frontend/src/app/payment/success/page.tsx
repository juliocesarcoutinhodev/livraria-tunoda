import { Suspense } from "react";
import PaymentReturn from "@/components/features/PaymentReturn";

export default function PaymentSuccessPage() {
  return (
    <Suspense
      fallback={
        <div className="min-h-screen bg-[#F7F6F2] flex items-center justify-center">
          <p className="font-inter text-sm text-[#2E2E2E] opacity-70">
            Confirmando seu pagamento...
          </p>
        </div>
      }
    >
      <PaymentReturn status="success" />
    </Suspense>
  );
}
