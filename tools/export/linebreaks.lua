-- Preserve HTML line breaks inside Markdown table cells.
-- All visual formatting is defined in style.docx.
function RawInline(element)
  if element.format == 'html' and element.text:match('^<br%s*/?>$') then
    return pandoc.LineBreak()
  end
end
