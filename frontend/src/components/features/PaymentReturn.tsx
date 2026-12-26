"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import Navigation from "@/components/layout/Navigation";
import SiteFooter from "@/components/layout/SiteFooter";
import { paymentService } from "@/services/paymentService";

type PaymentReturnStatus = "success" | "failure" | "pending";

interface PaymentReturnProps {
  status: PaymentReturnStatus;
}

const contentByStatus: Record<
  PaymentReturnStatus,
  { title: string; description: string; accent: string }
> = {
  success: {
    title: "Pagamento aprovado!",
    description:
      "Seu pagamento foi confirmado. Estamos redirecionando voce para o acompanhamento do pedido.",
    accent: "text-[#3A7D44]",
  },
  failure: {
    title: "Pagamento nao aprovado",
    description:
      "O pagamento nao foi concluido pelo Mercado Pago. Voce pode consultar o pedido ou voltar para a loja e tentar novamente.",
    accent: "text-red-600",
  },
  pending: {
    title: "Pagamento em processamento",
    description:
      "O Mercado Pago ainda esta processando o pagamento. Voce pode acompanhar o status pelo pedido.",
    accent: "text-[#2F5D8C]",
  },
};

export default function PaymentReturn({ status }: PaymentReturnProps) {
  const router = useRouter();
  const searchParams = useSearchParams();
  const externalReference = searchParams.get("external_reference");
  const [orderId, setOrderId] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(Boolean(externalReference));

  const content = contentByStatus[status];

  useEffect(() => {
    if (!externalReference) {
      return;
    }

    let isActive = true;

    const resolveOrder = async () => {
      try {
        const payment = await paymentService.getById(externalReference);
        if (!isActive) {
          return;
        }
        setOrderId(payment.orderId);

        if (status === "success" && payment.orderId) {
          router.replace(`/pedido/${payment.orderId}/confirmacao`);
        }
      } catch {
        // Mantem a pagina de retorno com os links de fallback.
      } finally {
        if (isActive) {
          setIsLoading(false);
        }
      }
    };

    void resolveOrder();

    return () => {
      isActive = false;
    };
  }, [externalReference, router, status]);

  const isRedirecting = status === "success" && Boolean(orderId);
  const showLoading = status === "success" && isLoading;
  const showActions = !showLoading && !isRedirecting;

  return (
    <div className="min-h-screen bg-[#F7F6F2]">
      <Navigation />

      <main className="pt-24 pb-16">
        <div className="max-w-xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="rounded-2xl bg-white p-8 shadow-sm text-center space-y-5">
            {showLoading ? (
              <>
                <h1 className="font-playfair text-2xl font-bold text-[#2E2E2E]">
                  Confirmando seu pagamento...
                </h1>
                <p className="text-sm font-inter text-[#2E2E2E] opacity-70">
                  Aguarde enquanto localizamos o seu pedido.
                </p>
              </>
            ) : (
              <>
                <h1
                  className={`font-playfair text-2xl font-bold ${content.accent}`}
                >
                  {content.title}
                </h1>
                <p className="text-sm font-inter text-[#2E2E2E] opacity-70 leading-relaxed">
                  {content.description}
                </p>
              </>
            )}

            {showActions && (
              <div className="flex flex-col gap-3 pt-2">
                {orderId ? (
                  <Link
                    href={`/pedido/${orderId}/confirmacao`}
                    className="w-full bg-[#2F5D8C] hover:bg-[#274A6F] text-white font-inter font-semibold py-3 px-6 rounded-xl transition-all"
                  >
                    Acompanhar pedido
                  </Link>
                ) : (
                  <Link
                    href="/pedido/consulta"
                    className="w-full bg-[#2F5D8C] hover:bg-[#274A6F] text-white font-inter font-semibold py-3 px-6 rounded-xl transition-all"
                  >
                    Consultar pedido
                  </Link>
                )}

                <Link
                  href="/"
                  className="w-full border border-[#2F5D8C] text-[#2F5D8C] hover:bg-[#2F5D8C] hover:text-white font-inter font-semibold py-3 px-6 rounded-xl transition-all"
                >
                  Voltar para a loja
                </Link>
              </div>
            )}
          </div>
        </div>
      </main>

      <SiteFooter />
    </div>
  );
}
