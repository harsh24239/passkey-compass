// Extracted visual reference. Fake display fixtures only; not production behavior.
import { Children, Fragment, cloneElement, isValidElement, type ReactNode } from 'react';
import Button from '../components/Button';
export default function separatePrimaryAction(
  node: ReactNode,
): {
  content: ReactNode
  action: ReactNode
} {
  if (
    !isValidElement<{
      kind?: string
      className?: string
      children?: ReactNode
    }>(node)
  )
    return { content: node, action: null }
  if (
    node.type === Button &&
    (!node.props.kind || node.props.kind === "primary")
  ) {
    return {
      content: null,
      action: cloneElement(node, { className: "w-full min-h-12 leading-6" }),
    }
  }
  if (node.type !== Fragment) return { content: node, action: null }
  let action: ReactNode = null
  const children = Children.toArray(node.props.children).map((child) => {
    if (action) return child
    const result = separatePrimaryAction(child)
    action = result.action
    return result.content
  })
  return { content: cloneElement(node, { children }), action }
}
