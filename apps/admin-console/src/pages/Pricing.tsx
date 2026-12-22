// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";

interface Price {
  id: string;
  region: string;
  pricePerKwh: number;
  currency: string;
  effectiveAt: string;
}

export default function Pricing() {
  const [prices, setPrices] = useState<Price[]>([]);

  useEffect(() => {
    fetch("/api/v1/admin/pricing", {
      credentials: "include",
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error("Unable to load pricing.");
        }

        return response.json();
      })
      .then(setPrices)
      .catch(() => setPrices([]));
  }, []);

  return (
    <section>
      <h2>Electricity Pricing</h2>

      <table>
        <thead>
          <tr>
            <th>Region</th>
            <th>Price</th>
            <th>Effective At</th>
          </tr>
        </thead>

        <tbody>
          {prices.map((price) => (
            <tr key={price.id}>
              <td>{price.region}</td>
              <td>
                {price.currency} {price.pricePerKwh.toFixed(2)}/kWh
              </td>
              <td>
                {new Date(price.effectiveAt).toLocaleString()}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}