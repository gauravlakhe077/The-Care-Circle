"use client"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import { Textarea } from "@/components/ui/textarea"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Badge } from "@/components/ui/badge"
import { Alert, AlertDescription } from "@/components/ui/alert"
import { Loader2, CheckCircle2, XCircle, AlertTriangle, HelpCircle, Play } from "lucide-react"

const API_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8000"

type Verdict = "supported" | "conditionally_supported" | "partially_supported" | "conflicted" | "unsupported" | "contradicted"

interface Claim {
  id: number
  text: string
  is_consequential: boolean
  verdict: Verdict | null
  confidence: number
  evidence: Array<{
    passage_text: string
    document_title: string
    relation: string
    reasoning: string
  }>
}

interface VerificationResult {
  verification_id: string
  original_text: string
  claims: Claim[]
  corrected_answer: string
  unanswered_questions: string[]
  llm_used: boolean
}

const DEMO_TEXT = "All competition travel expenses qualify for reimbursement."

export function AskVerify() {
  const [inputText, setInputText] = useState("")
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState<VerificationResult | null>(null)
  const [error, setError] = useState<string | null>(null)

  const runVerification = async (text: string) => {
    setLoading(true)
    setError(null)
    
    try {
      const response = await fetch(`${API_URL}/api/verify/`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          text,
          requester: "demo_user"
        })
      })

      if (!response.ok) {
        throw new Error(`Server error: ${response.statusText}`)
      }

      const data = await response.json()
      setResult(data)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Verification failed")
    } finally {
      setLoading(false)
    }
  }

  const runDemoScenario = () => {
    setInputText(DEMO_TEXT)
    runVerification(DEMO_TEXT)
  }

  const getVerdictColor = (verdict: Verdict | null): string => {
    switch (verdict) {
      case "supported": return "bg-green-100 text-green-800 border-green-200"
      case "conditionally_supported": return "bg-blue-100 text-blue-800 border-blue-200"
      case "partially_supported": return "bg-yellow-100 text-yellow-800 border-yellow-200"
      case "conflicted": return "bg-orange-100 text-orange-800 border-orange-200"
      case "unsupported": return "bg-gray-100 text-gray-800 border-gray-200"
      case "contradicted": return "bg-red-100 text-red-800 border-red-200"
      default: return "bg-gray-100 text-gray-800 border-gray-200"
    }
  }

  const getVerdictIcon = (verdict: Verdict | null) => {
    switch (verdict) {
      case "supported": return <CheckCircle2 className="h-4 w-4" />
      case "conditionally_supported": return <AlertTriangle className="h-4 w-4" />
      case "partially_supported": return <HelpCircle className="h-4 w-4" />
      case "conflicted": return <AlertTriangle className="h-4 w-4" />
      case "unsupported": return <HelpCircle className="h-4 w-4" />
      case "contradicted": return <XCircle className="h-4 w-4" />
      default: return null
    }
  }

  return (
    <div className="space-y-6">
      {/* Input Section */}
      <Card>
        <CardHeader>
          <CardTitle>Ask & Verify</CardTitle>
          <CardDescription>
            Enter a claim or AI-generated answer to verify against evidence
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div>
            <Textarea
              placeholder="Paste an AI-generated answer or claim to verify..."
              value={inputText}
              onChange={(e) => setInputText(e.target.value)}
              className="min-h-[120px]"
            />
          </div>
          
          <div className="flex space-x-3">
            <Button
              onClick={() => runVerification(inputText)}
              disabled={loading || !inputText.trim()}
              className="flex-1"
            >
              {loading ? (
                <>
                  <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                  Verifying...
                </>
              ) : (
                "Verify Claims"
              )}
            </Button>
            
            <Button
              onClick={runDemoScenario}
              variant="outline"
              disabled={loading}
            >
              <Play className="h-4 w-4 mr-2" />
              Run Demo Scenario
            </Button>
          </div>

          {error && (
            <Alert variant="destructive">
              <AlertDescription>{error}</AlertDescription>
            </Alert>
          )}
        </CardContent>
      </Card>

      {/* Results Section */}
      {result && (
        <>
          <Alert>
            <AlertDescription>
              Verification ID: <span className="font-mono">{result.verification_id}</span> — use this and the claim IDs below in Action Center.
            </AlertDescription>
          </Alert>
          {/* Claims Grid */}
          <Card>
            <CardHeader>
              <CardTitle>Claims Extracted & Verified</CardTitle>
              <CardDescription>
                {result.claims.length} claim(s) found • {result.llm_used ? "LLM Enhanced" : "Deterministic"} mode
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              {result.claims.map((claim, idx) => (
                <div
                  key={claim.id}
                  className="p-4 border rounded-lg space-y-3"
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <div className="flex items-center space-x-2 mb-2">
                        <span className="text-sm font-mono text-gray-500">
                          Claim #{idx + 1} · ID {claim.id}
                        </span>
                        {claim.is_consequential && (
                          <Badge variant="outline" className="text-xs">
                            Consequential
                          </Badge>
                        )}
                      </div>
                      <p className="text-gray-900 font-medium">{claim.text}</p>
                    </div>
                    
                    <Badge
                      className={`${getVerdictColor(claim.verdict)} border flex items-center space-x-1`}
                    >
                      {getVerdictIcon(claim.verdict)}
                      <span className="capitalize">
                        {claim.verdict?.replace(/_/g, " ")}
                      </span>
                    </Badge>
                  </div>

                  {/* Evidence */}
                  {claim.evidence.length > 0 && (
                    <div className="space-y-2">
                      <p className="text-sm font-medium text-gray-700">Evidence:</p>
                      {claim.evidence.map((ev, evIdx) => (
                        <div
                          key={evIdx}
                          className="p-3 bg-blue-50 border border-blue-200 rounded text-sm"
                        >
                          <p className="text-gray-700 italic mb-1">&quot;{ev.passage_text.substring(0, 150)}...&quot;</p>
                          <div className="flex items-center justify-between text-xs text-gray-600">
                            <span className="font-medium">{ev.document_title}</span>
                            <Badge variant="secondary" className="text-xs">
                              {ev.relation}
                            </Badge>
                          </div>
                          {ev.reasoning && (
                            <p className="mt-1 text-xs text-gray-600">{ev.reasoning}</p>
                          )}
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              ))}
            </CardContent>
          </Card>

          {/* Corrected Answer */}
          <div className="grid grid-cols-2 gap-6">
            <Card>
              <CardHeader>
                <CardTitle>Original Text</CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-gray-700 whitespace-pre-wrap">{result.original_text}</p>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle>Corrected Answer</CardTitle>
                <CardDescription>Using only verified evidence</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="prose prose-sm max-w-none">
                  <div className="text-gray-700 whitespace-pre-wrap">
                    {result.corrected_answer}
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Unanswered Questions */}
          {result.unanswered_questions.length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle>Unanswered Questions</CardTitle>
                <CardDescription>
                  These questions cannot be answered from available evidence
                </CardDescription>
              </CardHeader>
              <CardContent>
                <ul className="space-y-2">
                  {result.unanswered_questions.map((q, idx) => (
                    <li key={idx} className="flex items-start space-x-2">
                      <HelpCircle className="h-5 w-5 text-gray-400 mt-0.5 flex-shrink-0" />
                      <span className="text-gray-700">{q}</span>
                    </li>
                  ))}
                </ul>
              </CardContent>
            </Card>
          )}
        </>
      )}
    </div>
  )
}
