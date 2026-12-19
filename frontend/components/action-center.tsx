"use client"

import { FormEvent, useEffect, useState } from "react"
import { apiRequest } from "@/lib/api"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"

type LineItem = { id: number; description: string; amount: number | null; gate_decision: string; gate_reason: string }
type Action = { id: number; action_type: string; requester: string; verification_id: string; line_items: LineItem[] }

export function ActionCenter() {
  const [actions, setActions] = useState<Action[]>([])
  const [verificationId, setVerificationId] = useState("")
  const [claimIds, setClaimIds] = useState("")
  const [description, setDescription] = useState("")
  const [amount, setAmount] = useState("")
  const [message, setMessage] = useState("")
  const [busy, setBusy] = useState(false)

  const refresh = async () => setActions(await apiRequest<Action[]>("/api/actions/"))
  useEffect(() => { refresh().catch((error) => setMessage(error.message)) }, [])

  async function submit(event: FormEvent) {
    event.preventDefault(); setBusy(true); setMessage("")
    try {
      const dependencies = claimIds.split(",").map((value) => Number(value.trim())).filter(Number.isInteger)
      if (!verificationId.trim() || !dependencies.length || !description.trim()) throw new Error("Enter a verification ID, line item, and at least one claim ID.")
      await apiRequest<Action>("/api/actions/", { method: "POST", body: JSON.stringify({
        action_type: "reimbursement", requester: "local_user", verification_id: verificationId.trim(),
        idempotency_key: crypto.randomUUID(),
        line_items: [{ description: description.trim(), amount: amount ? Number(amount) : null, dependent_claim_ids: dependencies }],
      }) })
      setMessage("Action submitted to the evidence gate."); setDescription(""); setAmount(""); await refresh()
    } catch (error) { setMessage(error instanceof Error ? error.message : "Could not submit action.") }
    finally { setBusy(false) }
  }

  async function execute(id: number) {
    try { const result = await apiRequest<{ message?: string }>(`/api/actions/${id}/execute`, { method: "POST" }); setMessage(result.message || "Action executed."); await refresh() }
    catch (error) { setMessage(error instanceof Error ? error.message : "Action cannot be executed.") }
  }

  return <div className="space-y-6">
    <Card><CardHeader><CardTitle>Submit an action</CardTitle><CardDescription>Use the verification ID and claim IDs shown in Ask &amp; Verify. The backend decides which items can proceed.</CardDescription></CardHeader>
      <CardContent><form onSubmit={submit} className="grid gap-3 md:grid-cols-2">
        <input className="rounded-md border p-2" placeholder="Verification ID" value={verificationId} onChange={(e) => setVerificationId(e.target.value)} />
        <input className="rounded-md border p-2" placeholder="Dependent claim IDs (e.g. 12, 13)" value={claimIds} onChange={(e) => setClaimIds(e.target.value)} />
        <input className="rounded-md border p-2" placeholder="Line item description" value={description} onChange={(e) => setDescription(e.target.value)} />
        <input className="rounded-md border p-2" type="number" min="0" step="0.01" placeholder="Amount (optional)" value={amount} onChange={(e) => setAmount(e.target.value)} />
        <Button type="submit" disabled={busy}>{busy ? "Submitting…" : "Submit to gate"}</Button>
      </form>{message && <p role="status" className="mt-3 text-sm text-gray-700">{message}</p>}</CardContent>
    </Card>
    <Card><CardHeader><CardTitle>Recent actions</CardTitle></CardHeader><CardContent className="space-y-3">
      {actions.length === 0 && <p className="text-sm text-gray-600">No actions have been submitted.</p>}
      {actions.map((action) => <div key={action.id} className="rounded-md border p-4"><div className="mb-2 flex flex-wrap justify-between gap-2"><strong>Action #{action.id} · {action.action_type}</strong><span className="text-sm text-gray-600">Verification {action.verification_id}</span></div>
        {action.line_items.map((item) => <div key={item.id} className="flex flex-wrap justify-between gap-2 border-t py-2 text-sm"><span>{item.description}{item.amount != null ? ` · ${item.amount}` : ""}<span className="block text-gray-500">{item.gate_reason}</span></span><span className="font-semibold uppercase">{item.gate_decision}</span></div>)}
        {action.line_items.length > 0 && action.line_items.every((item) => item.gate_decision === "allowed") && <Button size="sm" onClick={() => execute(action.id)}>Execute allowed action</Button>}
      </div>)}
    </CardContent></Card>
  </div>
}
