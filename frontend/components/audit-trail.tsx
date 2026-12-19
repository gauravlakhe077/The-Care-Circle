"use client"

import { useCallback, useEffect, useState } from "react"
import { apiRequest } from "@/lib/api"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"

type AuditEntry = { id: number; timestamp: string; actor: string; action: string; entity_type: string | null; entity_id: number | null; details: Record<string, unknown> }

export function AuditTrail() {
  const [entries, setEntries] = useState<AuditEntry[]>([]); const [actor, setActor] = useState(""); const [action, setAction] = useState(""); const [error, setError] = useState("")
  const refresh = useCallback(async () => {
    const params = new URLSearchParams({ limit: "100" }); if (actor.trim()) params.set("actor", actor.trim()); if (action) params.set("action", action)
    try { setEntries(await apiRequest<AuditEntry[]>(`/api/audit/?${params}`)); setError("") }
    catch (reason) { setError(reason instanceof Error ? reason.message : "Could not load audit events.") }
  }, [actor, action])
  useEffect(() => { refresh() }, [refresh])
  return <Card><CardHeader><CardTitle>Audit Trail</CardTitle><CardDescription>Recent verifications, action decisions, and reviewer activity from the backend.</CardDescription></CardHeader>
    <CardContent className="space-y-4"><form className="flex flex-wrap gap-2" onSubmit={(e) => { e.preventDefault(); refresh() }}><input className="rounded-md border p-2" placeholder="Filter by actor" value={actor} onChange={(e) => setActor(e.target.value)} /><input className="rounded-md border p-2" placeholder="Exact action (optional)" value={action} onChange={(e) => setAction(e.target.value)} /><Button type="submit" variant="outline">Refresh</Button></form>
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}{!error && !entries.length && <p className="text-sm text-gray-600">No audit entries match these filters.</p>}
      <div className="space-y-2">{entries.map((entry) => <details key={entry.id} className="rounded-md border p-3"><summary className="cursor-pointer"><span className="font-medium">{entry.action}</span><span className="ml-2 text-sm text-gray-600">{entry.actor} · {new Date(entry.timestamp).toLocaleString()}</span></summary><p className="mt-2 text-sm text-gray-600">{entry.entity_type || "event"}{entry.entity_id != null ? ` #${entry.entity_id}` : ""}</p><pre className="mt-2 overflow-auto rounded bg-gray-50 p-2 text-xs">{JSON.stringify(entry.details, null, 2)}</pre></details>)}</div>
    </CardContent></Card>
}
