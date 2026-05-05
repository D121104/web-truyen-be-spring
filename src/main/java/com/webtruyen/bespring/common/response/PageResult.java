package com.webtruyen.bespring.common.response;

import java.util.List;

public record PageResult<T>(PageMeta meta, List<T> result) {
}
