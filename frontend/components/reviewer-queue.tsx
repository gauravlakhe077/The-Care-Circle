"use client"

import { FormEvent, useEffect, useState } from "react"
import { apiRequest } from "@/lib/api"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"

type QueueItem = { line_item_id: number; action_id: number; description: string; amount: number | null; gate_reason: string; action: { type: string; requester: string; created_at: string } }

export function ReviewerQueue() {
  const [items, setItems] = useState<QueueItem[]>([])
  const [reviewer, setReviewer] = useState("local_reviewer")
  const [justifications, setJustifications] = useState<Record<number, string>>({})
  const [message, setMessage] = useState("")
  const refresh = async () => setItems(await apiRequest<QueueItem[]>("/api/reviews/queue"))
  useEffect(() => { refresh().catch((error) => setMessage(error.message)) }, [])

  async function review(event: { preventDefault: () => void }, item: QueueItem, status: "approved" | "rejected") {
    event.preventDefault()
    const justification = justifications[item.line_item_id]?.trim()
    if (!justification) { setMessage("A justification is required for every review."); return }
    try {
      await apiRequest("/api/reviews/", { method: "POST", body: JSON.stringify({ line_item_id: item.line_item_id, reviewer, status, justification, override_evidence: false }) })
      setMessage(`Item ${item.line_item_id} ${status}.`); await refresh()
    } catch (error) { setMessage(error instanceof Error ? error.message : "Review could not be submitted.") }
  }

  return <Card><CardHeader><CardTitle>Reviewer Queue</CardTitle><CardDescription>Held items from the action gate. Every decision needs a recorded reason.</CardDescription></CardHeader>
    <CardContent className="space-y-4"><label className="block text-sm">Reviewer name<input className="mt-1 block w-full rounded-md border p-2 md:max-w-sm" value={reviewer} onChange={(e) => setReviewer(e.target.value)} /></label>
      {message && <p role="status" className="text-sm text-gray-700">{message}</p>}
      {!items.length && <p className="text-sm text-gray-600">No held items are waiting for review.</p>}
      {items.map((item) => <form key={item.line_item_id} onSubmit={(e) => review(e, item, "approved")} className="space-y-3 rounded-md border p-4">
        <div className="flex flex-wrap justify-between gap-2"><strong>{item.description}</strong><span className="text-sm">Action #{item.action_id} · {item.amount ?? "No amount"}</span></div>
        <p className="text-sm text-gray-600">{item.gate_reason}</p>
        <input className="w-full rounded-md border p-2" placeholder="Justification (required)" value={justifications[item.line_item_id] || ""} onChange={(e) => setJustifications({ ...justifications, [item.line_item_id]: e.target.value })} />
        <div className="flex gap-2"><Button type="submit">Approve with reason</Button><Button type="button" variant="outline" onClick={(e) => review(e, item, "rejected")}>Reject</Button></div>
      </form>)}
    </CardContent></Card>
}
